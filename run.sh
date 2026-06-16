#!/bin/bash
# ─────────────────────────────────────────────
#  ATM Management System — Compile & Run Script
# ─────────────────────────────────────────────

JAR="lib/sqlite-jdbc-3.45.3.0.jar:lib/slf4j-api-2.0.16.jar:lib/slf4j-simple-2.0.16.jar"
SRC_DIR="src"
OUT_DIR="out"

mkdir -p "$OUT_DIR" database

echo "Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > sources.txt
javac -cp "$JAR" -d "$OUT_DIR" @sources.txt
STATUS=$?
rm -f sources.txt

if [ $STATUS -ne 0 ]; then
  echo "Compilation FAILED. Check errors above."
  exit 1
fi

echo "Compilation successful. Launching ATM Management System..."
java -cp "$OUT_DIR:$JAR" atm.Main
