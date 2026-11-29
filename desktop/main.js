// Quackstar Racing for Windows: runs the game from files inside the app (no website needed).
const { app, BrowserWindow, dialog, shell, Menu } = require('electron');
const path = require('path');
const https = require('https');

const SITE = 'https://pking4111-sys.github.io/quackstar-racing/';

function createWindow() {
  const win = new BrowserWindow({
    width: 1280,
    height: 720,
    backgroundColor: '#1b1035',
    title: 'Quackstar Racing',
    icon: path.join(__dirname, 'game', 'icon-512.png'),
    autoHideMenuBar: true,
    webPreferences: { contextIsolation: true, nodeIntegration: false, backgroundThrottling: false },
  });
  Menu.setApplicationMenu(null);
  win.loadFile(path.join(__dirname, 'game', 'index.html'));
  // F11 toggles fullscreen
  win.webContents.on('before-input-event', (event, input) => {
    if (input.type === 'keyDown' && input.key === 'F11') {
      win.setFullScreen(!win.isFullScreen());
      event.preventDefault();
    }
  });
  // Links open in the normal browser, never inside the game window
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('https://')) shell.openExternal(url);
    return { action: 'deny' };
  });
  win.webContents.on('will-navigate', (event, url) => {
    if (!url.startsWith('file://')) { event.preventDefault(); if (url.startsWith('https://')) shell.openExternal(url); }
  });
  setTimeout(() => checkForUpdate(win), 4000);
}

// Asks the website which build is newest; offers the download if this copy is older.
function checkForUpdate(win) {
  https.get(SITE + 'app-version.json?t=' + Date.now(), (res) => {
    let body = '';
    res.on('data', (c) => { body += c; });
    res.on('end', () => {
      try {
        const info = JSON.parse(body);
        const mine = parseInt(app.getVersion().split('.')[2] || '0', 10);
        if (info.versionCode > mine && typeof info.exeUrl === 'string' && info.exeUrl.startsWith('https://')) {
          dialog.showMessageBox(win, {
            type: 'info',
            buttons: ['Download update', 'Later'],
            defaultId: 0,
            title: 'Update available',
            message: 'A new version of Quackstar Racing is ready.',
            detail: 'Download it, close this window and open the new file. Your coins and unlocks are kept.',
          }).then((r) => { if (r.response === 0) shell.openExternal(info.exeUrl); });
        }
      } catch (_) { /* offline or bad reply: keep playing */ }
    });
  }).on('error', () => {});
}

app.whenReady().then(createWindow);
app.on('window-all-closed', () => app.quit());
