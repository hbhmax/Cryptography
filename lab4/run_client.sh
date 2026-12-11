#!/bin/sh
java -cp out app.DhClient localhost ${1:-5555}
