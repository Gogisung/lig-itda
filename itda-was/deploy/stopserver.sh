#!/bin/bash
cd ~/itda
kill `cat process.pid`
rm -f process.pid