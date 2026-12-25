# Ringbreakers

An auto RPG for a round smartwatch (made for a Galaxy Watch 7), and the browser game it grew from.

| Folder | What it is |
| --- | --- |
| `browser/index.html` | The whole browser game in one file |
| `source/` | The watch app: plain Java, no Gradle, no Android Studio |
| `watch/` | What the watch downloads: `latest.txt` and `game-N.jar` |

## How updates reach the watch

The app on the watch is a small shell (`source/src/shell`). It carries a first version of the game and looks for `watch/latest.txt` when it opens and every 15 minutes while it is open. If the version there is higher than any it has had, it fetches the jar, checks its SHA-256 and starts it after the current fight. A version that crashes twice in its first ten seconds is dropped and the one before it comes back.

So an update is: raise the version, build, put two files in `watch/`, push. No PC and no installer.

```
latest.txt
version=2
file=game-2.jar
sha256=...
app=1
notes=Shown once on the watch after it updates.
```

`app` is the shell version the game needs (`Updater.APP`). It only goes up when a game needs something new from the shell, and then the PC installer has to be run again.

## Building

Needs Ubuntu packages `aapt zipalign apksigner dalvik-exchange android-sdk-platform-23`, a JDK, Node (`npm install` once for `svgpath`) and Python 3. In `source/`:

- `node gen.js` turns the fighters, bosses, worlds and icons in the browser game into `gen/game/Data.java`. Add new ones in the browser game first.
- `./try.sh 480 2000` runs the shipping app on stand-ins for Android's classes: launch, menus, saves, updates, broken updates, then 2000 random presses. Use 432 as well.
- `./desk.sh` builds the desktop tests. `Shot` saves screens as PNG, `Cast` draws every fighter in every form, `Bot` plays for hours to check the balance, `Soak` throws random teams and scenes at the game, and `Codes` compares save lines with ones written by the browser game.
- `./ship.sh "what changed"` raises `version.txt`, builds, and leaves the two files for `watch/` in `out/feed`.
- `./build.sh` makes `out/Ringbreakers.apk` for the PC installer. It needs `ringbreakers.keystore` and its password in `ringbreakers.pass`, which stay out of this repository. An update for the watch doesn't need them. Without the same key the app has to be uninstalled first, and that erases the progress on the watch.

## Worth knowing

- Sources end in `.java.in` so decimals can be written without the `f`; `conv.py` adds it. Write doubles as `1.5d`.
- Compiled against API 23 with Java 8 rules: no lambdas, no newer calls.
- The game talks to the shell only through `Cartridge` and `Host`. Keep both as they are.
- Saves are one short line (`Rules.code()`), the same as "Copy watch code" in the browser game. New things go at the end of the counters field, where older versions don't look, so an older game can still open the save. `Rules.join()` puts back what an older version left out.
- What a version says about itself when it arrives without notes is `Game.NOTES`.
