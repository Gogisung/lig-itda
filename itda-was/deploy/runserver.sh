#!/bin/bash
cd ~/itda
nohup /home/atas/itda/java17/bin/java -Xms2g -Xmx2g -jar was-0.0.1-SNAPSHOT.jar >/dev/null 2>&1 & echo $! > process.pid