#!/usr/bin/env bash
# Run Maven on JDK 21, which is the IntelliJ project SDK.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME_21:-/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
exec mvn "$@"
