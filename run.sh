#!/bin/bash
# Compiles the application and starts it. No Maven or Gradle needed.
# Usage: ./run.sh [path/to/app.properties]
cd "$(dirname "$0")" || exit 1
bash scripts/check-java.sh || exit 1
rm -rf out/main && mkdir -p out/main
javac -d out/main $(find src -name "*.java") || exit 1
java -cp out/main com.warehouse.Main "$@"
