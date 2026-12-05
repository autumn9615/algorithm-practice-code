cmake_minimum_required(VERSION 3.29)
project(VmScheduling_v1_4)

set(CMAKE_CXX_STANDARD 14)

include_directories(.)

add_executable(VmScheduling_v1_4
        main.cpp
        scheduler.cpp)
