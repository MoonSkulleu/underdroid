<p align="center">
  <img src="app/src/main/res/drawable-hdpi/logo.png" width="376" alt="UnderDroid" />
</p>

# UnderDroid

**UnderDroid** is the official Android launcher that runs your own copy of **UNDERTALE** on Android — fullscreen, with on-screen touch controls (D-pad + Z/X/C buttons) and no menus in the way: open the app and the game starts.

It is a customization of **[Winlator](https://github.com/brunodev85/winlator)** — an Android application that runs Windows (x86_64) applications using Wine and Box86/Box64 — with a first-run setup wizard, a ready-made Undertale controls profile, a custom main menu and a new look.

> **⚠ The game is NOT included.** UNDERTALE is the copyrighted work of **[Toby Fox](https://undertale.com)**. This repository contains no game files whatsoever. You must own a legal copy of the game (for example, the Steam version) and copy its files onto your device yourself.

## Features

- **Auto-launch** — after the one-time setup, opening the app starts UNDERTALE right away. Nothing else is reachable: this port runs Undertale and only Undertale.
- **Fullscreen** — the game fills the screen (aspect ratio preserved, with touch controls overlaid).
- **Custom main menu** — a simple UnderDroid menu (**Play / Settings / Credits**) that replaces the Winlator navigation menu entirely.
- **First-run setup wizard** — asks for all permissions, creates `/storage/emulated/0/UnderDroid`, verifies `UNDERTALE.exe` + `data.win`, and prepares everything automatically (container, shortcut and touch controls).
- **On-screen controls made for Undertale** — D-pad for movement/menu and **Z / X / C** buttons, matching the PC keyboard layout.
- **Exit closes everything** — the in-game **Exit** button shuts down the whole app (it does not drop you back into a Winlator menu).
- **Based on Winlator** — Wine, Box64, Mesa (Turnip/Zink), DXVK, VKD3D and the container system from Winlator.

## Requirements

- Android 8.0 or newer (API 26+), **ARM64 (arm64-v8a)** device with Vulkan support — that is virtually every phone and tablet sold in the last years
- Your own legally obtained copy of UNDERTALE
- Storage permission (requested as soon as the app opens)

> The APK ships a single native architecture (`arm64-v8a`), which is the "universal" build for **all ARM64 Android devices** (Android 8.0+). Old 32-bit-only (armeabi-v7a) and x86/x86_64 devices are not supported, because the bundled Wine/Box64 libraries are built for ARM64 only.

## How to use

1. **Install the APK** (from the [Releases page](../../releases), or build it yourself — see below).
2. **Open UnderDroid** and grant **all** the requested permissions (storage, notifications).
3. The first screen shows the **game folder**:

   ```
   /storage/emulated/0/UnderDroid
   ```

   - Tap **Create Folder** (creates it for you).
   - Using any file manager, copy **ALL files** from your UNDERTALE game folder into it — `UNDERTALE.exe`, `data.win`, all the `mus_*.ogg` music files, DLLs, etc. The game needs the complete folder.
4. Tap **Start**. UnderDroid will:
   - verify the game files,
   - install the system files (first launch only, ~60 MB),
   - create the game container and the **Undertale** shortcut with the touch controls already attached,
   - launch the game.
5. **To play again later**: just open UnderDroid — UNDERTALE starts automatically. The custom menu (**Play / Settings / Credits**) is only shown while the game is loading or if you leave it with the back button.

### In-game controls

| Control | Action |
|---|---|
| **D-pad** | Move / navigate menus |
| **Z** | Confirm / interact |
| **X** | Cancel / back (menu) |
| **C** | Extra key (as on PC) |
| **Back button** | Opens the side menu (keyboard, input controls, settings, exit) |

The side menu contains only: **Keyboard**, **Input Controls**, **Settings** and **Exit** (Exit closes the whole app). The controls can be moved, resized or replaced at any time via **Input Controls**; the profile used by the shortcut is `Undertale` (profile id 5).

## Building from source

```bash
# Requirements: JDK 17+, Android SDK (compileSdk 35), NDK 24.0.8215888, CMake 3.22.1
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

## How it was made

This project was developed with **[OpenCode](https://opencode.ai)**, an open-source AI coding agent, using the **MiMo-V2.6-Flash** AI model — from the initial package rename and setup wizard up to the runtime path-fixing and debugging described below.

- The starting point is the official **Winlator app source** ([brunodev85/winlator](https://github.com/brunodev85/winlator), LGPL-2.1), copied into this repository.
- The application package is **`com.moonskulleu.underdroid`** (renamed from Winlator's `com.winlator`). The rename was done completely and safely: Java packages and imports, the manifest, the FileProvider authority, the JNI native symbols (`Java_com_moonskulleu_underdroid_*`) and the hardcoded `/data/data/...` paths in the C++ code were all updated together, and the native library names (`libwinlator.so` etc.) were kept so the prebuilt/precompiled pieces still load. The `com.winlator` string no longer appears anywhere in this repository.
- **Added by this project:**
  - `SetupFragment` — the first-run setup screen that requests all permissions, creates `/storage/emulated/0/UnderDroid`, validates the game files, installs the rootfs, creates the container and the `.desktop` shortcut, then launches the game;
  - `MainMenuFragment` — the custom main menu (**Play / Settings / Credits**) that replaces the Winlator navigation drawer (the drawer is locked closed, and only Undertale can be launched);
  - `app/src/main/assets/inputcontrols/profiles/controls-5.icp` — the Undertale touch controls profile (D-pad + Z/X/C);
  - auto-launch of UNDERTALE on every app start after the setup;
  - fullscreen for the game, and an in-game **Exit** that closes the entire app instead of restarting into the Winlator menu;
  - launcher icons generated from a green-heart image (adaptive icon, monochrome variant, notification and shortcut icons);
  - rebranded strings/labels (app name, notifications, About dialog with full credits).
- **Shortcut format detail:** Winlator parses the shortcut's `Exec` line with a regex that destroys backslashes, so the generated shortcut uses forward slashes:

  ```ini
  [Desktop Entry]
  Exec=wine D:/UnderDroid/UNDERTALE.exe

  [Extra Data]
  controlsProfile=5
  forceFullscreen=1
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
