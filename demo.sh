#!/bin/sh
cd "$(dirname "$0")"
./build.sh
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out com.village.Main --demo
