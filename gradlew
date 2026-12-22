#!/usr/bin/env sh
set -eu

APP_BASE_NAME=${0##*/}
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)

if command -v java >/dev/null 2>&1; then
  JAVACMD=java
elif [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVACMD="$JAVA_HOME/bin/java"
else
  echo "ERROR: JAVA_HOME is not set and java is not in PATH." >&2
  exit 1
fi

GRADLE_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$GRADLE_JAR" ]; then
  mkdir -p "$APP_HOME/gradle/wrapper"
  curl -fsSL "https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar" -o "$GRADLE_JAR"
fi

exec "$JAVACMD" -Xmx1536m -Dfile.encoding=UTF-8 -jar "$GRADLE_JAR" "$@"
