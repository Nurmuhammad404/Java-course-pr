#!/bin/bash
# Compiles the application and the unit tests, then runs all JUnit 5 tests.
cd "$(dirname "$0")" || exit 1
bash scripts/check-java.sh || exit 1
rm -rf out/main out/test && mkdir -p out/main out/test
javac -d out/main $(find src -name "*.java") || exit 1
javac -d out/test -cp "out/main:lib/*" $(find test -name "*.java") || exit 1
java -cp "out/main:out/test:lib/*" scripts/RunTests.java
