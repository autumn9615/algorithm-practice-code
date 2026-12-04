// ============================================================================
// 首届 CCF 算法能力大赛（CACC）区域赛 T2 宝藏探测
// ----------------------------------------------------------------------------
// 题目描述
// 有 n 个探测点排成一排，第 i 个探测点的探测值为 energy[i]。由于地形原因，
// 其中连续 k 个探测点无法探测。这 k 个点的位置可以从中间任选，但两端至少
// 各要留下一个能探测的点。把所有能探测到的点的探测值中的最大值与最小值之
// 差称为这次探测的"差异值"，请你选择合适的无法探测区间，使差异值最小。
//
// 形式化地说：在 1 <= i <= n - k - 1 中选一个 i，令
//   a = energy[0], ..., energy[i-1]        （左边 i 个点）
//   b = energy[i+k], ..., energy[n-1]      （右边剩下的点）
// 求 max(max(a), max(b)) - min(min(a), min(b)) 的最小值。
//
// 输入格式
// 从标准输入读入数据。
// 第一行两个正整数 n，k（1 <= k <= n - 2，n <= 10^6）。
// 第二行 n 个整数 energy[0], ..., energy[n-1]。
//
// 输出格式
// 输出到标准输出。
// 输出一个整数，表示最小的差异值。
//
// 输入 #1（补的样例：最优点不在正中间，要把最大值和最小值一起圈掉）
//   6 3
//   4 2 100 3 0 5
// 输出 #1
//   3
//
// 输入 #2（补的边界样例：k = n - 2，只有一种圈法，答案只看两端）
//   5 3
//   4 100 1 50 9
// 输出 #2
//   5
//
// 输入 #3（补的样例：答案可以是 0，圈掉的区间正好拿走唯一的"异类"）
//   6 2
//   7 7 3 7 7 7
// 输出 #3
//   0
//
// 说明/提示
// 【样例说明】
//   样例 #1：n = 6, k = 3，i 可以取 1 或 2。i = 1 圈掉 2、100、3，剩下
//     4、0、5，差异值 5 - 0 = 5；i = 2 圈掉 100、3、0，剩下 4、2、5，
//     差异值 5 - 2 = 3。最小是 3。
//   样例 #2：k = 3 = n - 2，i 只能取 1，圈掉 100、1、50，剩下 4 和 9，
//     差异值 9 - 4 = 5。
//   样例 #3：i = 1 时圈掉 7、3，剩下的全是 7，差异值 0。
// 【评测用例规模与约定】
//   1 <= k <= n - 2 <= 10^6 - 2。n 最大 10^6 取自赛后回忆题解和几篇复现
//   文章（官方原始题面未公开），O(n^2) 的暴力在 10^6 下会超时。
//
// 思路（前缀/后缀最值预处理：O(n)）
//   一、先想暴力，但它会超时
//     枚举每个间隔起点 i（1 <= i <= n - k - 1），再扫一遍剩下 n - k 个
//     数求最值，复杂度 O(n^2)。n = 10^6 时约 10^12 次操作，必超时。
//     暴力只能用来对拍小数据，正式解法要继续优化。
//   二、关键观察：圈掉一段，数组被切成左右两段
//     间隔 [i, i+k) 的左边是 [0, i)，右边是 [i+k, n)。两段合起来的最值
//     就是"左边最值"和"右边最值"再取一次 max / min：
//         mx = max(左边最大值, 右边最大值)
//         mn = min(左边最小值, 右边最小值)
//     而左边的最值只和 i 有关、右边的最值也只和 i 有关，可以提前算好。
//   三、预处理前缀、后缀最值（各两个数组）
//     preMax[i] = max(energy[0..i])       preMin[i] = min(energy[0..i])
//     sufMax[i] = max(energy[i..n-1])     sufMin[i] = min(energy[i..n-1])
//     从左往右递推前缀，从右往左递推后缀，每个都是 O(n)。
//   四、枚举 i，取最小值
//         ans = 正无穷
//         for (i = 1; i <= n - k - 1; i++) {
//             mx = max(preMax[i-1], sufMax[i+k]);
//             mn = min(preMin[i-1], sufMin[i+k]);
//             ans = min(ans, mx - mn);
//         }
//   五、代码骨架（读入 + 预处理 + 枚举）
//         BufferedReader br = new BufferedReader(
//                 new InputStreamReader(System.in));
//         StringTokenizer st = new StringTokenizer(br.readLine());
//         int n = Integer.parseInt(st.nextToken());
//         int k = Integer.parseInt(st.nextToken());
//         int[] a = new int[n];
//         st = new StringTokenizer(br.readLine());
//         for (int i = 0; i < n; i++) a[i] = Integer.parseInt(st.nextToken());
//         ...（前缀、后缀各两个数组，再按上面的循环枚举）
//   六、拿样例 #1 走一遍（n = 6, k = 3, energy = [4,2,100,3,0,5]）
//         preMax = [4,4,100,100,100,100]
//         preMin = [4,2,2,2,0,0]
//         sufMax = [100,100,100,5,5,5]
//         sufMin = [0,0,0,0,0,5]
//         i = 1: mx = max(preMax[0], sufMax[4]) = max(4, 5) = 5
//                mn = min(preMin[0], sufMin[4]) = min(4, 0) = 0
//                差异值 5
//         i = 2: mx = max(preMax[1], sufMax[5]) = max(4, 5) = 5
//                mn = min(preMin[1], sufMin[5]) = min(2, 5) = 2
//                差异值 3
//         最小是 3，和样例一致。
//   七、坑和边界
//     ① i 的范围是 1 <= i <= n - k - 1：i = 0 时左边为空，i = n - k
//        时右边为空，都不合法。所以循环起点是 1，终点是 n-k-1。
//     ② n 达到 10^6，用 Scanner 读 10^6 个数会很慢，可能超时；要换成
//        BufferedReader + StringTokenizer。
//     ③ 如果担心数据不是严格一行 n 个数，可以写一个小工具方法：当前
//        StringTokenizer 没有 token 就再 readLine() 一次。
//     ④ 答案可能是 0（剩下的数全都相同），ans 的初值不要设成 0，要设成
//        Integer.MAX_VALUE 或第一个 i 算出来的值。
//     ⑤ k = n - 2 时只有 i = 1 一种选择，循环只跑一次，不需要特判。
//     ⑥ 四个 int 数组共 4 * 10^6 * 4 字节 = 16MB，内存没问题；如果内存
//        限制很紧，可以只留后缀两个数组，前缀最值边扫边更新，省一半。
//     ⑦ 为什么查 preMax[i-1] 和 sufMax[i+k]：洞占用下标
//        [i, i+k-1]，所以左段最后是 i-1，右段第一格是 i+k。
//        这两个查询范围刚好停在洞两侧，不会把洞里的数算进
//        剩余元素的最值。
//   八、复杂度
//     时间 O(n)，空间 O(n)。
//
//   其他能过的解法（了解即可）：
//     - 只开两个后缀数组 + 两个滚动变量：省内存版，思路完全一样。
//     - 滑动窗口 / std::set 维护两侧最值：能做但常数大，n = 10^6 时
//       容易超时，不如前缀/后缀数组直接。
// ============================================================================

import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception{
        // 先读入数据
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        // 读入 n 和 k，分别表示数组长度和要圈掉的长度（去掉的）
        int n = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        // 读入 energy 数组
        int[] energy = new int[n];
        st = new StringTokenizer(br.readLine());
        for(int i = 0; i < n; i++){
            energy[i] = Integer.parseInt(st.nextToken());
        }
        // 前缀最大值和最小值
        int[] preMax = new int[n];
        int[] preMin = new int[n];
        // 后缀最大值和最小值
        int[] sufMax = new int[n];
        int[] sufMin = new int[n];
        // 先给每个设置初始值
        preMax[0] = energy[0];
        preMin[0] = energy[0];
        sufMax[n - 1] = energy[n - 1];
        sufMin[n - 1] = energy[n - 1];
        // 从左往右遍历，求前面段数组的最大值还有最小值
        for(int i = 1; i < n; i++){
            preMax[i] = Math.max(preMax[i - 1], energy[i]);
            preMin[i] = Math.min(preMin[i - 1], energy[i]);
        }
        // 从右往左遍历，求后面段数组的最大值还有最小值
        for(int i = n - 2; i >= 0; i--){
            sufMax[i] = Math.max(sufMax[i + 1], energy[i]);
            sufMin[i] = Math.min(sufMin[i + 1], energy[i]);
        }
        // 枚举圈掉区间的起点，取差异值的最小值
        int ans = Integer.MAX_VALUE;
        for(int i = 1; i <= n - k - 1; i++){
            int mx = Math.max(preMax[i - 1], sufMax[i + k]);
            int mn = Math.min(preMin[i - 1], sufMin[i + k]);
            ans = Math.min(ans, mx - mn);
        }
        System.out.println(ans);
    }
}

