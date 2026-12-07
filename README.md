# SuzynDep Game Space V1

Native Android starter project for building on a phone using GitHub Actions (no PC required).

## Features
- Mobile Legends launcher (`com.mobile.legends`)
- Read-only battery level and battery temperature
- RAM usage monitor
- CPU core 0 frequency when Android exposes it
- Current display refresh-rate readout
- Shortcuts to Android display, DND, app-info, and write-settings pages
- User-provided artwork used as app icon

## Build from your phone
1. Create a GitHub repository named `SuzynDep-Game-Space`.
2. Upload all files and folders in this project to the repository root.
3. Open the repository's **Actions** tab.
4. Select **Build SuzynDep Game Space APK** and tap **Run workflow** (or push to `main`).
5. Open the completed workflow run, download artifact `SuzynDep-Game-Space-V1`, and extract it.
6. Install `app-debug.apk`. Android may ask you to allow installs from the browser/file manager.

## Important limitations
- This V1 is a control center and monitor, not a system overclocker.
- Android does not let an ordinary app force CPU/GPU clocks, change GPU governor, clear another app's private cache, or guarantee higher FPS.
- Refresh-rate and Do Not Disturb buttons open Android settings for the user to configure.
- Some CPU frequency files are hidden on retail Samsung firmware, so the monitor may show "Not accessible".
- The app does not modify Mobile Legends files or game data.

Package: `com.suzyndep.gamespace`
Min SDK: 26 (Android 8.0)
Compile/Target SDK: 35
