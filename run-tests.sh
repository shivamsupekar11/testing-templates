#!/bin/bash
#
#   Copyright (c) 2025 Logituit. All rights reserved.
#

# Script to run Eros Automation Tests
# This script should be placed in the same directory as testng.xml and config.properties

# Get the directory where this script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Check Java version (must be 17 or higher)
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
# Handle version "1.8" case (returns 1)
if [ "$JAVA_VERSION" -eq 1 ]; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f2)
fi

if [ -z "$JAVA_VERSION" ] || [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Error: Java 17 or higher is required. Found Java $JAVA_VERSION"
    exit 1
fi

# Build classpath from all JAR files in lib directory
if [ -d "lib" ]; then
    CLASSPATH=".:lib/*"
    # Note: Using "lib/*" is safer and cleaner than the for-loop in bash
else
    echo "Error: lib directory not found"
    exit 1
fi

# Check if testng.xml exists
if [ ! -f "testng.xml" ]; then
    echo "Error: testng.xml not found in current directory"
    exit 1
fi

# Create reports directory if it doesn't exist
mkdir -p reports

# Run TestNG
echo "Starting Eros Automation Tests..."
echo "Classpath: $CLASSPATH"
echo ""

# --- THE FIX IS HERE ---
# Changed "-d reports" to "-d reports/testng-raw"
java -cp "$CLASSPATH" org.testng.TestNG -d reports/testng-raw testng.xml

# Capture exit code
EXIT_CODE=$?

if [ $EXIT_CODE -eq 0 ]; then
    echo ""
    echo "Tests completed successfully!"
else
    echo ""
    echo "Tests completed with errors (Exit code: $EXIT_CODE)"
fi

exit $EXIT_CODE