@echo off
setlocal EnableExtensions
title Put Ringbreakers on your watch
cd /d "%~dp0"
set "ADB=platform-tools\adb.exe"
set "APK=Ringbreakers.apk"
set "LOG=install-log.txt"
set "FAILS=0"
echo Ringbreakers install log> "%LOG%"
cls
echo.
echo   RINGBREAKERS ON YOUR WATCH
echo   --------------------------
echo   Already on your watch? This updates it and keeps your progress.
echo.
if not exist "%APK%" goto unzip
if exist "%ADB%" goto start

echo   This needs Google's free connection tool, called adb.
echo   It downloads from Google into this folder. Nothing gets installed on your PC.
echo.
pause
echo.
curl.exe -L --fail -o adb.zip https://dl.google.com/android/repository/platform-tools-latest-windows.zip
if errorlevel 1 goto nodownload
tar.exe -xf adb.zip
del adb.zip
if not exist "%ADB%" goto nodownload

:start
echo.
echo   Looking for your watch...
echo   If Windows asks about adb, allow it on private networks.
%ADB% start-server >> "%LOG%" 2>&1
call :reconnect
call :findwatch
if defined WATCH goto install

:pair
echo.
echo   --------------------------------------------------------------
echo   ON YOUR WATCH
echo.
echo   1. Open Settings, then Developer options.
echo      No Developer options yet? Go to Settings, About watch,
echo      Software information, and tap Software version 5 times.
echo   2. Turn on: ADB debugging, Turn off automatic Wi-Fi,
echo      and Wireless debugging.
echo   3. Tap the words Wireless debugging, then Pair new device.
echo.
echo   You should now see a 6-digit code. Keep that screen awake.
echo   --------------------------------------------------------------
echo.
pause
echo.
echo   Looking for your watch on the network...
set "PAIR="
if %FAILS% geq 2 goto typeit
for /l %%i in (1,1,10) do if not defined PAIR call :seek
if defined PAIR echo   Found it at %PAIR%
if defined PAIR goto code
:typeit
set "PAIR="
echo   Copy the address from the watch this time.
echo.
set /p "PAIR=  Type the IP address and port, like 192.168.1.50:41234, then press Enter: "
if not defined PAIR goto pair

:code
echo.
set "CODE="
set /p "CODE=  Type the 6-digit code from the watch, then press Enter: "
if not defined CODE goto code
echo.
echo   Pairing...
%ADB% pair %PAIR% %CODE% > result.txt 2>&1 < nul
type result.txt >> "%LOG%"
findstr /i /c:"Successfully paired" result.txt > nul
if errorlevel 1 goto pairfailed
echo   Paired.
for /l %%i in (1,1,5) do if not defined WATCH call :retry
if defined WATCH goto install

for /f "tokens=1 delims=:" %%a in ("%PAIR%") do set "IP=%%a"
echo.
echo   Last step: press back once on the watch.
echo   The Wireless debugging page shows the address again, with a
echo   DIFFERENT number after the colon.
echo.
set "PORT="
set /p "PORT=  Type just that new number, then press Enter: "
if not defined PORT goto connectfailed
rem the whole address works here too
set "ADDR=%PORT%"
if "%PORT::=%"=="%PORT%" set "ADDR=%IP%:%PORT%"
%ADB% connect %ADDR% >> "%LOG%" 2>&1
call :findwatch
if not defined WATCH goto connectfailed

:install
echo.
echo   Connected to your watch. Installing...
%ADB% -s %WATCH% install -r "%APK%" > result.txt 2>&1
type result.txt >> "%LOG%"
findstr /c:"Success" result.txt > nul
if not errorlevel 1 goto done
findstr /c:"UPDATE_INCOMPATIBLE" result.txt > nul
if errorlevel 1 goto installfailed
%ADB% -s %WATCH% uninstall com.ringbreakers.watch >> "%LOG%" 2>&1
%ADB% -s %WATCH% install "%APK%" > result.txt 2>&1
type result.txt >> "%LOG%"
findstr /c:"Success" result.txt > nul
if errorlevel 1 goto installfailed

:done
echo   Installed.
rem from here on the app may put newer versions of itself in place
%ADB% -s %WATCH% shell appops set com.ringbreakers.watch REQUEST_INSTALL_PACKAGES allow > result.txt 2>&1 < nul
type result.txt >> "%LOG%"
set "BLOCKED="
findstr /c:"Error" result.txt > nul
if not errorlevel 1 set "BLOCKED=1"
findstr /c:"error" result.txt > nul
if not errorlevel 1 set "BLOCKED=1"
findstr /c:"Exception" result.txt > nul
if not errorlevel 1 set "BLOCKED=1"
if defined BLOCKED echo   The watch wouldn't allow in-game updates. Send Claude install-log.txt.
if not defined BLOCKED echo   The game can now update itself on the watch.
echo.
echo   --------------------------------------------------------------
echo   WANT YOUR PROGRESS FROM THE BROWSER GAME?
echo.
echo   Yes: in the browser game open Menu, Settings, Copy watch code.
echo        Then right-click in this window to paste it.
echo   No:  leave it empty.
echo   --------------------------------------------------------------
echo.
:askcode
set "SAVE="
set /p "SAVE=  Paste the code, or nothing, then press Enter: "
if not defined SAVE goto launch
set "SAVE=%SAVE:"=%"
if not "%SAVE:~0,3%"=="R1." goto badcode
%ADB% -s %WATCH% shell am start -n com.ringbreakers.watch/.Main --es save "%SAVE%" >> "%LOG%" 2>&1 < nul
goto finished

:badcode
echo.
echo   That isn't a watch code. It starts with R1 and a dot.
echo.
goto askcode

:launch
%ADB% -s %WATCH% shell am start -n com.ringbreakers.watch/.Main >> "%LOG%" 2>&1 < nul

:finished
echo.
echo   ==============================================================
echo   DONE. Ringbreakers is opening on your watch.
echo   ==============================================================
echo.
echo   Tap Turn on when the game offers news and steps, and it can tell
echo   you how the grind goes while it is closed.
echo.
echo   You don't need this PC for updates any more. They install from
echo   inside the game: Menu, Settings, Updates.
echo.
echo   Turn Wireless debugging off on the watch to save battery.
goto end

:unzip
echo   The game file isn't next to this one, so the zip is still packed.
echo   Close this, right-click the zip, choose Extract All, and run
echo   this file again from the new folder.
goto end

:nodownload
echo.
echo   The download from Google didn't work. Check your internet and
echo   run this file again.
goto end

:pairfailed
set /a FAILS+=1
echo.
echo   That code didn't work. The watch makes a new one each time, so
echo   press back on the watch, tap Pair new device again, and retry.
echo.
pause
goto pair

:connectfailed
echo.
echo   Paired, but the watch isn't answering yet. On the watch, turn
echo   Wireless debugging off and on, then run this file again.
echo   You won't need a code next time.
goto end

:installfailed
echo.
echo   The watch said no. This is what it answered:
echo.
type result.txt
echo.
echo   Send Claude a picture of this window.

:end
if exist result.txt del result.txt
echo.
pause
exit /b

:seek
for /f "tokens=3" %%a in ('%ADB% mdns services 2^>nul ^| findstr /c:"_adb-tls-pairing"') do call :ipv4 %%a PAIR
if not defined PAIR ping -n 2 127.0.0.1 > nul < nul
goto :eof

:retry
ping -n 2 127.0.0.1 > nul < nul
call :reconnect
call :findwatch
goto :eof

:reconnect
set "FOUND="
for /f "tokens=3" %%a in ('%ADB% mdns services 2^>nul ^| findstr /c:"_adb-tls-connect"') do call :ipv4 %%a FOUND
if defined FOUND %ADB% connect %FOUND% >> "%LOG%" 2>&1
goto :eof

:findwatch
set "WATCH="
for /f "skip=1 tokens=1,2" %%a in ('%ADB% devices') do if "%%b"=="device" call :iswatch %%a
goto :eof

:iswatch
%ADB% -s %1 shell getprop ro.build.characteristics > result.txt 2>&1 < nul
findstr /i /c:"watch" result.txt > nul
if not errorlevel 1 set "WATCH=%1"
goto :eof

:ipv4
rem keep it only if it looks like 192.168.1.50:41234
set "SEEN=%1"
if "%SEEN:~0,1%"=="[" goto :eof
for /f "tokens=5 delims=.:" %%e in ("%SEEN%") do set "%2=%SEEN%"
goto :eof
