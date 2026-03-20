#!/bin/bash
set -e

# Configuration
GRADLE_VERSION="8.5"
GRADLE_HOME="${HOME}/.gradle/wrapper/gradle-${GRADLE_VERSION}"
GRADLE_ZIP="/tmp/gradle-${GRADLE_VERSION}-bin.zip"
GRADLE_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"

# Install gradle if not present
if [ ! -d "$GRADLE_HOME" ]; then
    echo "Installing Gradle ${GRADLE_VERSION}..."
    mkdir -p "$(dirname "$GRADLE_HOME")"
    
    # Download gradle
    echo "Downloading Gradle from ${GRADLE_URL}..."
    if command -v wget &> /dev/null; then
        wget -q -O "$GRADLE_ZIP" "$GRADLE_URL"
    elif command -v curl &> /dev/null; then
        curl -s -o "$GRADLE_ZIP" "$GRADLE_URL"
    else
        echo "Error: Neither wget nor curl is available"
        exit 1
    fi
    
    # Extract
    echo "Extracting Gradle..."
    unzip -q -o "$GRADLE_ZIP" -d "$(dirname "$GRADLE_HOME")"
    
    # Clean up
    rm -f "$GRADLE_ZIP"
    echo "Gradle installed successfully!"
fi

# Run gradle with the specific version
export GRADLE_HOME
export PATH="${GRADLE_HOME}/bin:${PATH}"

echo "Using Gradle from: ${GRADLE_HOME}/bin/gradle"
gradle --version
echo ""
echo "Running: gradle lwjgl3:run"
gradle lwjgl3:run
