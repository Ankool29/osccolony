cmake_minimum_required(VERSION 3.22.1)
project(osccolony CXX)

set(CMAKE_CXX_STANDARD 17)
find_package(oboe REQUIRED CONFIG)

add_library(osccolony SHARED jni.cpp)
# -O2 fixé : sans lui, l'APK debug compile sans optimisation et le son craque.
target_compile_options(osccolony PRIVATE -O3 -Wall)
target_link_libraries(osccolony oboe::oboe log android)
