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
version=4
file=game-4.jar
sha256=...
app=1
notes=Shown once on the watch after it updates.
shell=5
shellname=1.3
apk=app-5.apk
apksha256=...
apkkb=390
apknotes=Shown before the app itself is renewed.
```

`shell` is the `versionCode` of the newest app. When it is higher than the one on the watch, the game offers it in Settings, under Updates: `Updater` fetches the APK, checks its SHA-256, and `Fitter` hands it to Android's `PackageInstaller`, which only takes it if it carries the same signature. Android closes the game while it swaps the app, and `Herald` posts a notification when it is done. For this the app needs the right to install apps, which the PC installer sets once with `appops`. Apps before 1.3 can't do any of this.

`app` is the shell version the game needs (`Updater.APP`, now 3). It only goes up when a game can't run without something new from the shell, and then the PC installer has to be run again. Version 3 of the game still says `app=1`: it runs in the first shell too, only without notifications and steps.

## While the game is closed

- `Main` plans an alarm when the game leaves the screen. `Herald` in the shell answers it about every half hour, reads the step counter once, and calls `Ghost.work(context, now, steps)` in the newest game by name.
- `Ghost` loads the save, lets the team grind for the minutes that went by (`Grind.grind`), stores it and answers with lines: `post` for a notification, `wake` for when to look again. So what the notifications say can change with an update from the web, without the installer.
- The offline grind stops after 24 hours, and so do the alarms. With notifications off there are no alarms at all; the minutes are worked out when the game opens.
- The watch asks once for permission to post notifications and to count steps. Both can be turned on later on the Grind page. Steps never leave the watch.
- `GameView` closes the game after 5 minutes without a touch (2, 15 or never in Settings), draws at 30 frames a second between big moments and 60 during them and while touched, and darkens the picture after 30 seconds. Smooth and Saver are the other two battery settings.

## Building

Needs Ubuntu packages `aapt zipalign apksigner dalvik-exchange`, the Android 14 `android.jar` (path in `SDK`), a JDK, Node (`npm install` once for `svgpath`) and Python 3. In `source/`:

- `node gen.js` turns the fighters, bosses, worlds and icons in the browser game into `gen/game/Data.java`. Add new ones in the browser game first.
- `./try.sh 480 2000` runs the shipping app on stand-ins for Android's classes: launch, menus, grinding while closed, steps, notifications, saves, updates, broken updates, then 2000 random presses. Use 432 as well.
- `./desk.sh` builds the desktop tests. `Shot` saves screens as PNG, `Cast` draws every fighter in every form, `Bot` plays for hours to check the balance, `Soak` throws random teams and scenes at the game, and `Codes` compares save lines with ones written by the browser game.
- `./ship.sh "what changed in the game" "what changed in the app"` raises `version.txt`, builds, and leaves the files for `watch/` in `out/feed`. When the shell or the manifest has changed, raise `versionCode` and `versionName` first.
- `./build.sh` makes `out/Ringbreakers.apk` for the PC installer. It needs `ringbreakers.keystore` and its password in `ringbreakers.pass`, which stay out of this repository. An update for the watch doesn't need them. Without the same key the app has to be uninstalled first, and that erases the progress on the watch.

## Worth knowing

- Sources end in `.java.in` so decimals can be written without the `f`; `conv.py` adds it. Write doubles as `1.5d`.
- Compiled against API 34 with Java 8 rules: no lambdas, and nothing newer than API 30 without a check.
- What a game asks the app for beyond `Host` (`fit`, `fitting`, `edition`) it looks up by name, so it still runs on older apps.
- The game talks to the shell only through `Cartridge` and `Host`. Keep both as they are.
- Saves are one short line (`Rules.code()`), the same as "Copy watch code" in the browser game. New things go at the end of the counters field, where older versions don't look, so an older game can still open the save. `Rules.join()` puts back what an older version left out.
- `Ghost.work` is called by name from the shell, like `Play`. Keep its name and what it takes as they are.
- What a version says about itself when it arrives without notes is `Game.NOTES`.
