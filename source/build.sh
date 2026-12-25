#!/bin/bash
# build.sh [name]: makes the game (out/game.jar, what an update carries) and the app with that game built in (out/<name>.apk)
set -e; cd "$(dirname "$0")"; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; AJ=/usr/share/java/com.android.android-23.jar; NAME=${1:-Ringbreakers}; V=$(cat version.txt)
JC="javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath $AJ"; DX="dalvik-exchange --dex --min-sdk-version=26"
[ -f gen/game/Data.java ] || node gen.js; python3 conv.py; rm -rf out/shell out/game out/apk out/pack out/assets gen/first; mkdir -p out/shell out/game out/apk out/pack gen/first
for f in gen/game/*.java; do sed 's/com\.ringbreakers\.game/com.ringbreakers.first/g' $f > gen/first/$(basename $f); done
$JC -d out/shell gen/shell/*.java gen/first/*.java 2>&1 | grep -v "^Note" || true
$JC -cp out/shell -d out/game gen/game/*.java 2>&1 | grep -v "^Note" || true
[ -f out/shell/com/ringbreakers/watch/Main.class ] && [ -f out/shell/com/ringbreakers/first/Play.class ] && [ -f out/game/com/ringbreakers/game/Play.class ]
$DX --output=out/pack/classes.dex out/game; (cd out/pack && rm -f ../game.jar && TZ=UTC touch -t 202601010000 classes.dex && zip -q -9 -X ../game.jar classes.dex)
cp -r assets out/assets; echo $V > out/assets/game.txt
[ -f ringbreakers.keystore ] || { echo "version $V: made out/game.jar. The app itself needs ringbreakers.keystore, so it was not built."; exit 0; }
$DX --output=out/apk/classes.dex out/shell
aapt package -f -M AndroidManifest.xml -S res -A out/assets -I $AJ -F out/apk/base.apk
(cd out/apk && aapt add base.apk classes.dex >/dev/null)
zipalign -f -p 4 out/apk/base.apk out/apk/aligned.apk
apksigner sign --ks ringbreakers.keystore --ks-pass file:ringbreakers.pass --min-sdk-version 30 --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --out out/$NAME.apk out/apk/aligned.apk
echo "version $V"; ls -la out/$NAME.apk out/game.jar
