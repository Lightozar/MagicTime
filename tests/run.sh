#!/bin/bash
set -e
OUT=$(mktemp -d)
javac -d "$OUT" app/src/main/java/com/magictime/ClockEngine.java tests/Test.java
java -cp "$OUT" Test
rm -rf "$OUT"
