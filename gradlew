#!/bin/sh
exec java -Xmx64m -Xms64m -Dorg.gradle.appname=$(basename "$0") -classpath "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
