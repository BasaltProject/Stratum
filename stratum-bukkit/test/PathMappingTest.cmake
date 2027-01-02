file(REMOVE_RECURSE "${OUT}")
file(MAKE_DIRECTORY "${OUT}/server/.basalt/bukkit/shadow/tmp")
file(GLOB _sources "${SOURCE_DIR}/java/org/basaltmc/stratum/bukkit/fs/*.java")
execute_process(
    COMMAND "${JAVAC}" --release 25 -proc:none -d "${OUT}/classes" ${_sources}
        "${SOURCE_DIR}/test/java/PathMappingTest.java"
    COMMAND_ERROR_IS_FATAL ANY)
execute_process(
    COMMAND "${JAVA}" "-javaagent:${AGENT}" "-Djava.io.tmpdir=${OUT}/server/.basalt/bukkit/shadow/tmp"
        -cp "${OUT}/classes" PathMappingTest
    WORKING_DIRECTORY "${OUT}/server"
    COMMAND_ERROR_IS_FATAL ANY)
