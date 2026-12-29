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
version=6
file=game-6.jar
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

`app` is the shell version the game needs (`Updater.APP`, now 3). It only goes up when a game can't run without something new from the shell, and then the PC installer has to be run again. Version 6 of the game still says `app=1`: it runs in the first shell too, only without notifications, steps and the real map.

## While the game is closed

- `Main` plans an alarm when the game leaves the screen. `Herald` in the shell answers it about every half hour, reads the step counter once, and calls `Ghost.work(context, now, steps)` in the newest game by name.
- `Ghost` loads the save, lets the team grind for the minutes that went by (`Grind.grind`), stores it and answers with lines: `post` for a notification, `wake` for when to look again. So what the notifications say can change with an update from the web, without the installer.
- The offline grind stops after 24 hours, and so do the alarms. With notifications off there are no alarms at all; the minutes are worked out when the game opens.
- The watch asks once for permission to post notifications and to count steps. Both can be turned on later on the Grind page. Steps never leave the watch.

## The battery

- `GameView` closes the game after 5 minutes without a touch (2, 15 or never in Settings), but not on the map while the player walks.
- Smart draws 60 frames a second while somebody plays and 30 when they only watch. After 12 seconds without a touch the stage and the buttons go dark and the fighters stay bright; an OLED screen only uses power for what shines. Smooth never saves anything. Long keeps the stage dark and draws 30 or 20. Below 15% battery Long is used whatever the setting says.
- The accelerometer tells when the arm hangs down (gravity along the band for 3.5 seconds, after the watch was held up at least once). Then nothing is drawn at all, the time counts for the grind, and after a minute the watch may turn its screen off.
- `gauge` and `weigh` measure what each setting costs, in percent an hour, and Settings shows it.

## The attacks

- Every fighter's super attack and ultimate is a scene in `arts/supers.txt`. `arts/jabs.txt` holds the normal attacks of Mythic, Cosmic and fused fighters, and `arts/forms.txt` the shapes they throw around. Bosses, captains and titans share the scenes in `Fight`.
- The scenes are written in a small Java, once for both games. `node arts/arts.js ../browser/index.html` turns them into the block between `/*ARTS*/` and `/*END ARTS*/` in the page, and into `src/game/Arts.java.in` and `src/game/Form.java.in`. Change the text files, not what comes out.
- `h.go(share, big)` lands a part of the damage. The shares add up to 1, and whatever is left lands at the end. `dir` is 1 to the right and -1 to the left: tournament rivals use the same scenes from the other side. Titans don't move, so what happens to the target goes through `tb`.
- `arts/engine.js` draws all this in the browser, `Magic` and `Form` on the watch. Anything new has to go into both.
- After `./desk.sh`, `Art` plays every attack from both sides, on titans too, and says what each asks of the watch: `java -cp out/desk com.ringbreakers.game.Art assets/ all`. With `sheet out.png 8 192 sol:u` it draws one, frame by frame.
- `Flash` counts how often the screen flashes, because fast flashing can make some people ill: `java -cp out/desk com.ringbreakers.game.Flash assets/ all`. The first number must stay at six or lower (three flashes in a second over a quarter of the screen). Impact frames go from dark to light for that reason, and `shake` is softer when it comes again within a moment.

## The loot map

- Places are counted in cells: zoom 18 tiles, about 95 metres wide in London. `Roam.spawn` works out from a cell and the half hour what lies there, so the same place holds the same thing for everyone, with no server. Loot only lies next to streets and paths people can walk, never at schools, hospitals, playgrounds, railways and the like.
- `Folio` fetches vector tiles (zoom 14) from OpenFreeMap and keeps the last 150 on the watch. `Trek` fetches the 25 around the player when there is internet and remembers places that had no map for the next time. `Atlas` reads them, `Chart` draws them onto a sheet that then only has to be moved and turned.
- Map data is from OpenStreetMap, by way of OpenFreeMap and OpenMapTiles; the map and Settings say so. "Walk there" hands the way to Google Maps, which needs no key for that.
- With the screen off, `Walk` in the shell passes every position to `Scout.walk(context, now, latitude, longitude, accuracy)` in the newest game by name. It picks up what nobody guards and answers with lines: `text` for the quiet notification, `buzz`, `post` and `stop`. After 20 minutes without getting anywhere it stops.
- `Town` is a made-up place in the same form, for indoors and for the browser game. Where the player is never leaves the watch, apart from asking OpenFreeMap for the tiles around them.

## Building

Needs Ubuntu packages `aapt zipalign apksigner dalvik-exchange`, the Android 14 `android.jar` (path in `SDK`), a JDK, Node (`npm install` once for `svgpath`) and Python 3. In `source/`:

- `node gen.js` turns the fighters, bosses, worlds and icons in the browser game into `gen/game/Data.java`. Add new ones in the browser game first.
- `./try.sh 480 2000` runs the shipping app on stand-ins for Android's classes: launch, menus, grinding while closed, steps, notifications, a walk with the loot map, saves, updates, broken updates, then 2000 random presses. Use 432 as well.
- The map tests want zoom 14 tiles named `x.y` in `/tmp/tiles`; the ones used so far are Zurich, from the test data of tileserver-gl.
- `./desk.sh` builds the desktop tests. `Shot` saves screens as PNG, `Cast` draws every fighter in every form, `Bot` plays for hours to check the balance, `Soak` throws random teams and scenes at the game, and `Codes` compares save lines with ones written by the browser game.
- `./ship.sh "what changed in the game" "what changed in the app"` raises `version.txt`, builds, and leaves the files for `watch/` in `out/feed`. When the shell or the manifest has changed, raise `versionCode` and `versionName` first.
- `./build.sh` makes `out/Ringbreakers.apk` for the PC installer. It needs `ringbreakers.keystore` and its password in `ringbreakers.pass`, which stay out of this repository. An update for the watch doesn't need them. Without the same key the app has to be uninstalled first, and that erases the progress on the watch.

## Worth knowing

- Sources end in `.java.in` so decimals can be written without the `f`; `conv.py` adds it. Write doubles as `1.5d`.
- Compiled against API 34 with Java 8 rules: no lambdas, and nothing newer than API 30 without a check.
- What a game asks the app for beyond `Host` (`fit`, `fitting`, `edition`) it looks up by name, so it still runs on older apps.
- The game talks to the shell only through `Cartridge` and `Host`. Keep both as they are.
- Saves are one short line (`Rules.code()`), the same as "Copy watch code" in the browser game. New things go at the end of the counters field, where older versions don't look, so an older game can still open the save. `Rules.join()` puts back what an older version left out.
- `Ghost.work` and `Scout.walk` are called by name from the shell, like `Play`. Keep their names and what they take as they are.
- What a version says about itself when it arrives without notes is `Game.NOTES`.
