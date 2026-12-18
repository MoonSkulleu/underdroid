<p align="center">
  <img src="app/src/main/res/drawable-hdpi/logo.png" width="376" alt="UnderDroid" />
</p>

# UnderDroid

**UnderDroid** is an unofficial Android launcher that runs your own copy of **UNDERTALE** on Android, with on-screen touch controls (D-pad + Z/X/C buttons).

It is a customization of **[Winlator](https://github.com/brunodev85/winlator)** — an Android application that runs Windows (x86_64) applications using Wine and Box86/Box64 — with a first-run setup wizard, a ready-made Undertale controls profile and a new look.

> **⚠ The game is NOT included.** UNDERTALE is the copyrighted work of **[Toby Fox](https://undertale.com)**. This repository contains no game files whatsoever. You must own a legal copy of the game (for example, the Steam version) and copy its files onto your device yourself.

## Features

- **First-run setup wizard** — tells you exactly where to put the game files, creates the folder, verifies `UNDERTALE.exe` + `data.win`, and prepares everything automatically (container, shortcut and touch controls).
- **On-screen controls made for Undertale** — D-pad for movement/menu and **Z / X / C** buttons, matching the PC keyboard layout.
- **Based on Winlator 11.3** — Wine, Box64, Mesa (Turnip/Zink), DXVK, VKD3D and the full container system from Winlator.

## Requirements

- Android 8.0 or newer (API 26+), **arm64-v8a** device with Vulkan support
- Your own legally obtained copy of UNDERTALE
- Storage permission (requested on first launch)

## How to use

1. **Install the APK** (`app/build/outputs/apk/debug/app-debug.apk`, or build it yourself — see below).
2. **Open UnderDroid** and grant the storage permission.
3. The first screen shows the **game folder**:

   ```
   /storage/emulated/0/Download/UnderDroid
   ```

   - Tap **Create Folder** (creates it for you).
   - Using any file manager, copy **ALL files** from your UNDERTALE game folder into it — `UNDERTALE.exe`, `data.win`, all the `mus_*.ogg` music files, DLLs, etc. The game needs the complete folder.
4. Tap **Start**. UnderDroid will:
   - verify the game files,
   - install the system files (first launch only, ~60 MB),
   - create the game container and the **Undertale** shortcut with the touch controls already attached,
   - launch the game.
5. **To play again later**: open UnderDroid and tap **Undertale** on the Shortcuts screen.

### In-game controls

| Control | Action |
|---|---|
| **D-pad** | Move / navigate menus |
| **Z** | Confirm / interact |
| **X** | Cancel / back (menu) |
| **C** | Extra key (as on PC) |
| **Back button** | Opens the side menu (keyboard, controls, exit, …) |

The controls can be moved, resized or replaced at any time via **Input Controls** in the side menu. The profile used by the shortcut is `Undertale` (profile id 5).

## Building from source

```bash
# Requirements: JDK 17+, Android SDK (compileSdk 35), NDK 24.0.8215888, CMake 3.22.1
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

## How it was made

- The starting point is the official **Winlator app source** ([brunodev85/winlator](https://github.com/brunodev85/winlator), v11.3, LGPL-2.1), copied into this repository.
- The `com.winlator` package name was **kept on purpose**: the native C++ code and the file provider authority hardcode `/data/data/com.winlator/...` paths, so renaming the package would break the app.
- **Added by this project:**
  - `SetupFragment` — the first-run setup screen that creates `/storage/emulated/0/Download/UnderDroid`, validates the game files, installs the rootfs, creates the container and the `.desktop` shortcut, then launches the game;
  - `app/src/main/assets/inputcontrols/profiles/controls-5.icp` — the Undertale touch controls profile (D-pad + Z/X/C);
  - launcher icons generated from a green-heart image (adaptive icon, monochrome variant, notification and shortcut icons);
  - rebranded strings/labels (app name, notifications, About dialog with full credits).
- **Shortcut format detail:** Winlator parses the shortcut's `Exec` line with a regex that destroys backslashes, so the generated shortcut uses forward slashes:

  ```ini
  [Desktop Entry]
  Exec=wine D:/UnderDroid/UNDERTALE.exe

  [Extra Data]
  controlsProfile=5
  ```

## Credits

Everything that is not originally from this project:

- **[Winlator](https://github.com/brunodev85/winlator)** by **brunodev85** ([winlator.org](https://winlator.org)) — the base application this project is built on (LGPL-2.1)
- **GLIBC Patches** by [Termux Pacman](https://github.com/termux-pacman/glibc-packages)
- **[Wine](https://www.winehq.org/)**
- **Box86/Box64** by [ptitSeb](https://github.com/ptitSeb)
- **Mesa** (Turnip/Zink/VirGL) ([mesa3d.org](https://www.mesa3d.org))
- **[DXVK](https://github.com/doitsujin/dxvk)**
- **[VKD3D](https://gitlab.winehq.org/wine/vkd3d)**
- **[CNC DDraw](https://github.com/FunkyFr3sh/cnc-ddraw)**
- **UNDERTALE** by **[Toby Fox](https://undertale.com)** — all game assets, art, music and the green-heart artwork used for the app icon belong to him. This project is unaffiliated with Toby Fox and ships **no game files**.

## License

- The application code is licensed under the **GNU LGPL-2.1** — the same license as [Winlator](https://github.com/brunodev85/winlator) (see [LICENSE](LICENSE)).
- UNDERTALE © Toby Fox — not included, not affiliated, not licensed.
