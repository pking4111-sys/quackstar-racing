#!/bin/bash
# compile the desktop stand-in
cd "$(dirname "$0")"; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; python3 conv.py
rm -rf out/desk; mkdir -p out/desk; javac -nowarn -encoding UTF-8 -d out/desk $(ls gen/game/*.java | grep -v "Pen.java\|Play.java\|GameView.java\|Keep.java\|Ghost.java\|Trek.java\|Folio.java\|Scout.java") test/com/ringbreakers/game/*.java 2>&1 | grep -v "^Picked\|^Note"
