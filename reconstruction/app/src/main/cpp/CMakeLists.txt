cmake_minimum_required(VERSION 3.22.1)
project(utcclock CXX)

add_library(utcclock SHARED native-lib.cpp)
target_compile_features(utcclock PRIVATE cxx_std_17)
