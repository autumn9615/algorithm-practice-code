#include <array>
#include <unordered_map>
#include <vector>
#include <cstdlib>
using namespace std;

// ============================================================================
// 工程题 T5：你要实现的就是下面这个 Scheduler 类。
// main.cpp 里已经写好了评测器，会自动调用这里的三个方法；
// 你不要读输入，也不要输出，只要维护状态并返回正确结果。
//
// 这道题等价于“把虚拟机放进物理机”的在线装箱问题：
//   1. init(n, c, m)          初始有 n 台物理机，每台 c 个 vcpu、m GB 内存。
//   2. create(id, vcpu, mem)  来一台虚拟机，要占 vcpu 和 mem，
//                             返回 {放在哪台物理机, 本次扩容台数}。
//   3. remove(id)             删除一台虚拟机，把它占的资源还回去。
//
// 你要维护的状态（相当于 Java 里的成员变量）：
//   - 每台物理机还剩多少 vcpu / 内存。
//   - 每个虚拟机 id 对应哪台机器、占了多少资源（删除时要还回去）。
// ============================================================================

// ---------------------------------------------------------------------------
// C++ 语法小抄（和 Java 对照，只列本题会用到的）
// ---------------------------------------------------------------------------
// vector<PM> machines;
//   ≈ Java 的 ArrayList<PM> machines。
//   machines.push_back(x) ≈ machines.add(x)
//   machines.size()       ≈ machines.size()
//   machines[i]           ≈ machines.get(i)（本题直接用下标更方便）
//
// unordered_map<int, array<int, 3>> vmLoc;
//   ≈ Java 的 HashMap<Integer, int[]> vmLoc。
//   array<int, 3> 就是长度固定为 3 的 int 数组。
//   插入：vmLoc[id] = {机器编号, 占用vcpu, 占用内存};
//   查找：auto it = vmLoc.find(id);
//         if (it == vmLoc.end()) 表示没找到；
//         it->first 是键（id），it->second 是值（那个长度 3 的数组）。
//   删除：vmLoc.erase(id);
//
// pair<int, int> p = make_pair(机器编号, 扩容台数);
//   Java 里没有内置 pair，本题用 pair 表示两个返回值。
//   p.first  = 第一个值（机器编号）
//   p.second = 第二个值（扩容台数，0 表示没扩容）
//
// struct PM {
//     int freeCpu;
//     int freeMem;
// };
//   ≈ Java 的 static class PM，只是 C++ 里字段默认就是成员变量。
//
// C++ 里 int 和 size_t 比较：
//   machines.size() 返回的是无符号整数，和 int i 比较通常没问题，
//   但更稳妥的写法是 for (int i = 0; i < (int)machines.size(); i++)。

// ---------------------------------------------------------------------------
// 物理机状态：每台机器还剩多少 vcpu 和内存
// ---------------------------------------------------------------------------
struct Scheduler {
    // 每台物理机的剩余资源
    struct PM {
        int freeCpu;
        int freeMem;
    };

    // 状态一：所有物理机，下标就是物理机编号
    vector<PM> machines;

    // 状态二：虚拟机 id -> {物理机编号, 占用vcpu, 占用内存}
    unordered_map<int, array<int, 3>> vmLoc;

    // init 传进来的满配容量，扩容新机器时要用
    int capCpu;
    int capMem;

    Scheduler() {}

    // -------------------------------------------------------------------------
    // 初始化：一开始有 n 台空闲物理机，每台 c 个 vcpu、m GB 内存
    // -------------------------------------------------------------------------
    // 要做的事：
    //   1. 记录每台物理机的满配容量 c 和 m，扩容时要用。
    //   2. 建 n 台机器，每台的 freeCpu = c，freeMem = m。
    //   3. 清空之前的虚拟机记录（vmLoc），防止重复 init 时残留旧状态。
    // 没有返回值。
    void init(int n, int c, int m) {
        capCpu = c;
        capMem = m;

        machines.clear();
        for (int i = 0; i < n; i++) {
            PM pm;
            pm.freeCpu = c;
            pm.freeMem = m;
            machines.push_back(pm);
        }

        vmLoc.clear();
    }

    // -------------------------------------------------------------------------
    // 创建虚拟机：id 是虚拟机编号，vcpu 和 mem 是它要占用的资源
    // 返回值 pair<int,int>：
    //   first  = 放在哪台物理机（机器编号）
    //   second = 本次扩容台数（0 表示没扩容）
    // -------------------------------------------------------------------------
    // 思路（First Fit，最容易懂的合法解法）：
    //   1. 从第 0 台物理机开始找，找到第一台满足：
    //        freeCpu >= vcpu 且 freeMem >= mem
    //      的机器。
    //   2. 找到后：
    //        - 扣掉这台机器的资源
    //        - 记录 vmLoc[id] = {机器编号, vcpu, mem}
    //        - 返回 {机器编号, 0}
    //   3. 如果一台都找不到：
    //        - 扩容 1 台新机器，新机器 freeCpu = capCpu，freeMem = capMem
    //        - 再把虚拟机放进去，扣掉资源
    //        - 记录 vmLoc[id] = {新机器编号, vcpu, mem}
    //        - 返回 {新机器编号, 1}
    // 注意：扩容时 capCpu/capMem 是 init 时传进来的满配值，
    //       新机器是“满血”机器，一定会装得下。
    pair<int, int> create(int id, int vcpu, int mem) {
        for (int i = 0; i < (int)machines.size(); i++) {
            if (machines[i].freeCpu >= vcpu && machines[i].freeMem >= mem) {
                machines[i].freeCpu -= vcpu;
                machines[i].freeMem -= mem;
                vmLoc[id] = {i, vcpu, mem};
                return make_pair(i, 0);
            }
        }

        PM pm;
        pm.freeCpu = capCpu - vcpu;
        pm.freeMem = capMem - mem;
        int pos = (int)machines.size();
        machines.push_back(pm);
        vmLoc[id] = {pos, vcpu, mem};
        return make_pair(pos, 1);
    }

    // -------------------------------------------------------------------------
    // 删除虚拟机：把 id 对应的虚拟机占的资源还回它所在的那台物理机
    // -------------------------------------------------------------------------
    // 思路：
    //   1. 在 vmLoc 里找 id。
    //      - 找不到：说明状态有问题，本题保证不会发生；可以什么都不做。
    //      - 找到：取它占的机器编号、占用 vcpu、占用 mem。
    //   2. 从 vmLoc 里删除这个 id（否则以后会误以为它还占着资源）。
    //   3. 把这些资源加回 machines[机器编号] 的 freeCpu / freeMem。
    // 没有返回值。
    void remove(int id) {
        auto it = vmLoc.find(id);
        if (it == vmLoc.end()) {
            return;
        }

        int pos = it->second[0];
        int usedCpu = it->second[1];
        int usedMem = it->second[2];
        machines[pos].freeCpu += usedCpu;
        machines[pos].freeMem += usedMem;
        vmLoc.erase(it);
    }
};
