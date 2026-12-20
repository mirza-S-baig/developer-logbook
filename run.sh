#!/bin/bash

javac -cp "lib/*" -d out src/com/logbook/*.java || exit 1

java -cp "out:lib/*" com.logbook.Main
