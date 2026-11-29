#!/bin/sh
set -e
cd "$(dirname "$0")"
mkdir -p out
find src -name '*.java' > sources.txt
javac -encoding UTF-8 -d out @sources.txt
echo "Compilation OK -> out/"
