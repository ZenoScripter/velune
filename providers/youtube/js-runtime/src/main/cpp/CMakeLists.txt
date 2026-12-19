cmake_minimum_required(VERSION 3.22.1)
project(velunejs C)

set(QUICKJS_NG_DIR ${CMAKE_CURRENT_SOURCE_DIR}/../../../../../../vendor/quickjs-ng)

add_library(velunejs SHARED
    velune_js_jni.c
    ${QUICKJS_NG_DIR}/quickjs-amalgam.c
)
target_include_directories(velunejs PRIVATE ${QUICKJS_NG_DIR})
target_compile_definitions(velunejs PRIVATE _GNU_SOURCE NDEBUG)
target_compile_options(velunejs PRIVATE -O2 -fvisibility=hidden -ffunction-sections -fdata-sections -w)
target_link_options(velunejs PRIVATE -Wl,--gc-sections -Wl,-z,max-page-size=16384)
target_link_libraries(velunejs PRIVATE m)
