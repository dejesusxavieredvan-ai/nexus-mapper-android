#!/usr/bin/env sh
# Gradle wrapper script for GitHub Actions / Linux / Termux
DEFAULT_JVM_OPTS=""
GRADLE_OPTS=""
APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

MAX_FD="maximum"
warn () {
    echo "$*"
}
die () {
    echo
    echo "$*"
    echo
    exit 1
}

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

if command -v gradle >/dev/null 2>&1 ; then
    exec gradle "$@"
fi

if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

if ! command -v "$JAVACMD" >/dev/null 2>&1 ; then
    die "ERROR: JAVA_HOME is not set and java command could not be found."
fi

exec "$JAVACMD" $DEFAULT_JVM_OPTS $GRADLE_OPTS -cp "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
