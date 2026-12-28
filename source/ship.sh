#!/bin/bash
# ship.sh "what changed in the game" ["what changed in the app"]: gives the game its next version number, builds it, and lays out the update in out/feed. The app goes along with it; raise versionCode and versionName in AndroidManifest.xml when it has changed.
set -e; cd "$(dirname "$0")"; [ -n "$1" ] || { echo "say what changed"; exit 1; }
V=$(($(cat version.txt)+1)); echo $V > version.txt; ./build.sh; rm -rf out/feed; mkdir -p out/feed; cp out/game.jar out/feed/game-$V.jar
C=$(sed -n 's/.*versionCode="\([0-9]*\)".*/\1/p' AndroidManifest.xml); N=$(sed -n 's/.*versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml); cp out/Ringbreakers.apk out/feed/app-$C.apk
printf 'version=%s\nfile=game-%s.jar\nsha256=%s\napp=1\nnotes=%s\n' $V $V "$(sha256sum out/game.jar | cut -d' ' -f1)" "$1" > out/feed/latest.txt
printf 'shell=%s\nshellname=%s\napk=app-%s.apk\napksha256=%s\napkkb=%s\napknotes=%s\n' $C $N $C "$(sha256sum out/Ringbreakers.apk | cut -d' ' -f1)" $(($(stat -c %s out/Ringbreakers.apk)/1024)) "$2" >> out/feed/latest.txt; cat out/feed/latest.txt
