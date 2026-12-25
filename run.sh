#!/bin/bash
cd "$(dirname "$0")" || exit 1

mkdir -p out data
javac -cp "lib/*" -d out $(find src -name "*.java") || exit 1
java -cp "out:lib/*" com.logbook.Main
