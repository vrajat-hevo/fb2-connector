#!/bin/bash
set -uo pipefail

# import hevo_utils.sh from base image for logging functions
source hevo_utils.sh

# import hevo_dataplane_utils.sh for utility functions
source hevo_dataplane_utils.sh

# local variables are defined in small case
# environment variables are defined in upper case

# exit codes
# 0: Success
# 3: Java Process OOM
# 73: Required environment variable not set
# 74: Missing arguments
# 75: Config files not found
# 76: Java process not found
# 77: Java process not running

# Trap SIGTERM SIGINT SIGABRT SIGSEGV SIGTERM and call sigterm_handler
trap 'sigterm_handler "$?"' SIGTERM SIGINT SIGABRT SIGSEGV SIGTERM
trap 'pre_exit' EXIT

set_environment_variables() {
    # if ENABLE_PROFILING is not set, set it to false
    if [ -z "${ENABLE_PROFILING:-}" ]; then
        ENABLE_PROFILING="false"
    fi

    # Set heap memory variables using util function
    set_heap_variables

    # Set gc logging variables using util function
    set_gc_logging_variables

    # Set JFR recording variables using util function
    set_jfr_recording_variables

}

pre_exit() {
    #Check if heap dump exists, if it does, the upload it
    check_heap_dump

    # Upload GC log if required
    upload_gc_log

    # Upload profiling files if required
    upload_profiling_files

    # Wait for log router to process the logs
    wait_for_log_router
}

# Function to build Java arguments
build_java_args() {
    local args

    # build base Java arguments
    args=($(build_data_plane_java_args))

    # build jfr arguments if profiling is enabled
    args+=($(build_profiling_java_args))

    # Add the JAR and its inputs at the end
    args+=(
        "-jar"
        "connector.jar"
        "-i"
        "${1}" # First argument to the script(task id json)
        "-t"
        "${2}" # Second argument to the script(task context)
        "-c"
        "${S3_CONFIG_PATH}" # S3 config path
        "--config-bucket-region"
        "${CONFIG_S3_BUCKET_REGION}"
        "--config-source"
        "S3_STORE"
        "-l"
        "hevo_app_config_encryption_key"
        "-r"
        "${AWS_REGION}"
    )

    # Export the array so it can be accessed globally
    JAVA_ARGS=("${args[@]}")
}

start_java_process() {
    log_info "Starting Connector Service"
    # Start Java application with the built Java arguments
    java "${JAVA_ARGS[@]}" &
    # Get the Java process ID
    JAVA_PID=$!
    wait "$JAVA_PID"
}

check_heap_dump() {
    hevo-heap-dump-uploader '/opt/jvm-metrics'
}

# Start the main script execution
setup_logging
validate_required_env_vars "$@"
set_environment_variables

# Build Java arguments
build_java_args "$1" "$2"

# Start Java process
start_java_process

hevo_exit 0
