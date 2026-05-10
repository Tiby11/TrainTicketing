#!/bin/sh
if [ -n "$JAVA_HOME" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
    if [ ! -x "$JAVA_CMD" ]; then
        echo "Error: JAVA_HOME is set but java executable not found at $JAVA_CMD" >&2
        exit 1
    fi
else
    JAVA_CMD="java"
    which java > /dev/null 2>&1
    if [ $? -ne 0 ]; then
        echo "Error: JAVA_HOME is not set and no 'java' command found in PATH." >&2
        exit 1
    fi
fi

if [ -h "$0" ]; then
    SCRIPT="$(readlink -f "$0")"
else
    SCRIPT="$0"
fi
SCRIPT_DIR="$(cd "$(dirname "$SCRIPT")" && pwd)"

MAVEN_PROJECTBASEDIR="$SCRIPT_DIR"
MAVEN_WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"

if [ -f "$MAVEN_WRAPPER_PROPERTIES" ]; then
    DISTRIBUTION_URL=$(grep 'distributionUrl' "$MAVEN_WRAPPER_PROPERTIES" | sed 's/distributionUrl=//')
fi

MAVEN_USER_HOME="${MAVEN_USER_HOME:-$HOME/.m2}"
MAVEN_WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_LAUNCHER="org.apache.maven.wrapper.MavenWrapperMain"

DIST_NAME=$(basename "$DISTRIBUTION_URL" .zip)
MAVEN_HOME="$MAVEN_USER_HOME/wrapper/dists/$DIST_NAME"

if [ ! -d "$MAVEN_HOME/bin" ]; then
    echo "Downloading Maven from $DISTRIBUTION_URL"
    mkdir -p "$MAVEN_HOME"
    TMP_DOWNLOAD="$MAVEN_HOME/download.zip"
    if command -v curl > /dev/null 2>&1; then
        curl -fsSL "$DISTRIBUTION_URL" -o "$TMP_DOWNLOAD"
    elif command -v wget > /dev/null 2>&1; then
        wget -q "$DISTRIBUTION_URL" -O "$TMP_DOWNLOAD"
    else
        echo "Neither curl nor wget found. Please install Maven manually." >&2
        exit 1
    fi
    unzip -q "$TMP_DOWNLOAD" -d "$MAVEN_HOME"
    rm "$TMP_DOWNLOAD"
    EXTRACTED=$(find "$MAVEN_HOME" -maxdepth 1 -mindepth 1 -type d | head -1)
    if [ -n "$EXTRACTED" ] && [ "$EXTRACTED" != "$MAVEN_HOME" ]; then
        mv "$EXTRACTED"/* "$MAVEN_HOME"/
        rmdir "$EXTRACTED"
    fi
    echo "Maven installed to $MAVEN_HOME"
fi

MAVEN_CMD="$MAVEN_HOME/bin/mvn"
if [ ! -x "$MAVEN_CMD" ]; then
    chmod +x "$MAVEN_CMD"
fi

exec "$MAVEN_CMD" "$@"
