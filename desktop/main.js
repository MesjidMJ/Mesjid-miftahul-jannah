const { app, BrowserWindow, shell } = require('electron');

function createWindow() {
  const win = new BrowserWindow({
    width: 1100,
    height: 820,
    minWidth: 360,
    minHeight: 600,
    autoHideMenuBar: true,
    title: 'Miftahul Jannah Yangsan',
    webPreferences: { nodeIntegration: false, contextIsolation: true }
  });
  win.loadURL('https://mesjidmj.github.io/Mesjid-miftahul-jannah/');
  win.webContents.setWindowOpenHandler(({ url }) => {
    shell.openExternal(url);
    return { action: 'deny' };
  });
}
app.whenReady().then(createWindow);
app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit(); });
