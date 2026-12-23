#!/bin/bash
# Stops with a clear message if no JDK 17 or newer is available. Used by run.sh and test.sh.
if ! command -v javac >/dev/null 2>&1; then
    echo "Java JDK was not found. Install JDK 17 or newer from https://adoptium.net and try again."
    exit 1
fi
major=$(javac -version 2>&1 | sed -E 's/^javac ([0-9]+).*/\1/')
if [ "$major" -lt 17 ] 2>/dev/null; then
    echo "Your Java is too old (javac $major). Install JDK 17 or newer from https://adoptium.net and try again."
    exit 1
fi
