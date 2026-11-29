#!/bin/bash
# Compile all sources into the out/ directory.
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src -name "*.java")
echo "Compiled successfully."
