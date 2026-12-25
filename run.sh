#!/bin/bash
set -o pipefail
cd "$(dirname "$0")" || exit 1

mkdir -p out data
find src -name "*.java" -print0 | xargs -0 javac --release 17 -cp "lib/*" -d out || exit 1
exec java -cp "out:lib/*" com.logbook.Main
