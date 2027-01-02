# The BungeeCord and Velocity facades, built here and compiled into the proxy so that a download needs nothing else.
set(STRATUM_PROXY_FACADES "AUTO" CACHE STRING "Embed the Java facades: ON, OFF, or AUTO (when a JDK 21 or newer is found)")
set(_embed ${CMAKE_CURRENT_BINARY_DIR}/embed)
set(_files ${_embed}/bungee.jar ${_embed}/bungee.txt ${_embed}/velocity.jar ${_embed}/velocity.txt)
file(MAKE_DIRECTORY ${_embed})

set(_jdk OFF)
if(NOT STRATUM_PROXY_FACADES STREQUAL "OFF")
    # The JDK belongs to the build machine, so a cross build's sysroot must not hide it
    foreach(_tool javac jar)
        # A cross build looks in / before the hints, where the runners keep an older JDK
        if(DEFINED ENV{JAVA_HOME})
            find_program(_${_tool} ${_tool} PATHS $ENV{JAVA_HOME}/bin NO_CACHE NO_DEFAULT_PATH NO_CMAKE_FIND_ROOT_PATH)
        endif()
        find_program(_${_tool} ${_tool} NO_CACHE NO_CMAKE_FIND_ROOT_PATH)
    endforeach()
    if(_javac AND _jar)
        execute_process(COMMAND ${_javac} -version OUTPUT_VARIABLE _version ERROR_VARIABLE _version)
        if(_version MATCHES "javac ([0-9]+)" AND CMAKE_MATCH_1 GREATER_EQUAL 21)
            set(_jdk ON)
        endif()
    endif()
    if(NOT _jdk AND STRATUM_PROXY_FACADES STREQUAL "ON")
        message(FATAL_ERROR "STRATUM_PROXY_FACADES needs javac and jar of a JDK 21 or newer; set JAVA_HOME")
    endif()
endif()
message(STATUS "Java plugin facades: ${_jdk}")

basalt_module(stratum-proxy
    SOURCES src/ProxyEmbedded.cpp
    DEPENDS basalt::proxy-plugins
)
set_source_files_properties(src/ProxyEmbedded.cpp PROPERTIES OBJECT_DEPENDS "${_files}"
                            COMPILE_DEFINITIONS "BASALT_PROXY_EMBED_DIR=\"${_embed}\"")
if(NOT _jdk)
    foreach(_file IN LISTS _files)
        file(WRITE ${_file} "")
    endforeach()
    return()
endif()

cmake_path(GET _javac PARENT_PATH _java_bin)
file(GLOB_RECURSE _sources CONFIGURE_DEPENDS ${STRATUM_DIR}/stratum-bungee/java/*.java
     ${STRATUM_DIR}/stratum-velocity/java/*.java ${STRATUM_DIR}/stratum-bungee/scripts/*
     ${STRATUM_DIR}/stratum-velocity/scripts/*)
add_custom_command(OUTPUT ${_files}
    COMMAND ${CMAKE_COMMAND} -E env --modify "PATH=path_list_prepend:${_java_bin}" -- ${BASALT_BASH}
            ${CMAKE_CURRENT_SOURCE_DIR}/scripts/build-facades.sh ${CMAKE_CURRENT_BINARY_DIR}/work ${_embed}
    COMMAND ${CMAKE_COMMAND} -E touch ${_files}
    DEPENDS ${_sources} ${CMAKE_CURRENT_SOURCE_DIR}/scripts/build-facades.sh
    COMMENT "Building the BungeeCord and Velocity facades"
    VERBATIM
)

# A cross build's tests run on the target, which has no JDK
if(BASALT_BUILD_TESTS AND NOT CMAKE_CROSSCOMPILING)
    add_test(NAME stratum-proxy-plugin-smoke-test
        COMMAND ${CMAKE_COMMAND} "-DPROXY=$<TARGET_FILE:basalt-proxy>" "-DJAVAC=${_javac}" "-DJAR=${_jar}"
            "-DLIBRARIES=${CMAKE_CURRENT_BINARY_DIR}/work" "-DOUT=${CMAKE_CURRENT_BINARY_DIR}/plugin-smoke-test"
            -P "${CMAKE_CURRENT_SOURCE_DIR}/test/PluginSmokeTest.cmake")
    set_tests_properties(stratum-proxy-plugin-smoke-test PROPERTIES TIMEOUT 300 RUN_SERIAL TRUE
        ENVIRONMENT "ASAN_OPTIONS=detect_leaks=0:handle_segv=0")
endif()
