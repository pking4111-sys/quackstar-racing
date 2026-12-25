#!/bin/bash
# ship.sh "what changed": gives the game its next version number, builds it, and lays out the update in out/feed
set -e; cd "$(dirname "$0")"; [ -n "$1" ] || { echo "say what changed"; exit 1; }
V=$(($(cat version.txt)+1)); echo $V > version.txt; ./build.sh; rm -rf out/feed; mkdir -p out/feed; cp out/game.jar out/feed/game-$V.jar
printf 'version=%s\nfile=game-%s.jar\nsha256=%s\napp=1\nnotes=%s\n' $V $V "$(sha256sum out/game.jar | cut -d' ' -f1)" "$1" > out/feed/latest.txt; cat out/feed/latest.txt
