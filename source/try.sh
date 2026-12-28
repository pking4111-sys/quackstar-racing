#!/bin/bash
# try.sh width [moves] [renew]: runs the shipping app on stand-ins for Android's classes
set -e; cd "$(dirname "$0")"; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; python3 conv.py; T=/tmp/wt; rm -rf $T/jars $T/files $T/assets $T/cls $T/g; mkdir -p $T/jars $T/files $T/assets $T/cls $T/g
mkdir -p $T/first; rm -f $T/first/*; for f in gen/game/*.java mock/com/ringbreakers/game/Probe.java; do sed 's/com\.ringbreakers\.game/com.ringbreakers.first/g' $f > $T/first/$(basename $f); done
javac -nowarn -encoding UTF-8 -d $T/cls $(find mock -name "*.java" | grep -v /game/) gen/shell/*.java $T/first/*.java 2>&1 | grep -v "^Note" || true
game(){ # version, line to add
  rm -rf $T/g/$1; mkdir -p $T/g/$1/src $T/g/$1/cls; cp gen/game/*.java mock/com/ringbreakers/game/Probe.java $T/g/$1/src; [ -n "$2" ] && sed -i "$2" $T/g/$1/src/GameView.java
  javac -nowarn -encoding UTF-8 -cp $T/cls -d $T/g/$1/cls $T/g/$1/src/*.java 2>&1 | grep -v "^Note" || true; (cd $T/g/$1/cls && zip -q -r ../../../jars/$1.jar .); }
game 2; game 3 's/super(c);host=h;/super(c);host=h;if(host!=null)throw new RuntimeException("Broken on purpose");/'; game 4 's/idle=up-touched;g.walking/idle=up-touched;if(idle>3000)throw new RuntimeException("Fell over on purpose");g.walking/'; game 5
cp assets/*.ttf $T/assets; echo 1 > $T/assets/game.txt
exec java -Djava.awt.headless=true -Dfonts=$PWD/assets/ -cp $T/cls com.ringbreakers.watch.Try $1 "$(cat test/save.txt)" $2 $3 2>&1
