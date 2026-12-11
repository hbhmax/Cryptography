#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out app.DhServer 5555 ${1:-RIJNDAEL-128-128} ${2:-256}
