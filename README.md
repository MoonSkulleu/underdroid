<p align="center">
  <img src="app/src/main/res/drawable-hdpi/logo.png" width="376" alt="UnderDroid" />
</p>

<p align="center">
  <a href="https://moonskulleu.github.io/underdroid/"><b>🌐 Official website — download the latest release, guides and links</b></a>
</p>

# UnderDroid

**UnderDroid** runs your own copy of **UNDERTALE** on Android — fullscreen, at 60 FPS, with on-screen touch controls (D-pad + Z/X/C buttons) and support for any physical gamepad: open the app and the game starts.

It is a **native runner** — no Windows, no Wine, no Box86/Box64 and no emulation layer at all. The current version (**v2.1.4**) is a small (~8 MB) C++/SDL2 app, an Android build of **[gmrunner](https://github.com/KliffDesaix/gmrunner)** (GPL-3.0), that reads the game's own `data.win` and executes its GameMaker bytecode directly on your phone. The older v1.x releases were based on **[Winlator](https://github.com/brunodev85/winlator)** and are kept available as legacy builds.

> **⚠ The game is NOT included.** UNDERTALE is the copyrighted work of **[Toby Fox](https://undertale.com)**. This repository contains no game files whatsoever. You must own a legal copy of the game (for example, the Steam version) and copy its files onto your device yourself.

## 🚀 Native version (v2.1.4)

The current build runs UNDERTALE **natively** — no Wine, no Box64, no emulation layer at all. It is an Android build of **[gmrunner](https://github.com/KliffDesaix/gmrunner)** (GPL-3.0), an open-source runner that reads the game's own `data.win` and executes its GameMaker bytecode with a VM written from scratch (no YoYo Games code), skinned as UnderDroid: **same app name, same package (`com.moonskulleu.underdroid`), same icon and the same game folder** as the older releases.

| | v1.1 (Winlator) | **v2.1.4 (native)** |
|---|---|---|
| Size | ~185 MB | **~8 MB** |
| Engine | Wine + Box64 (x86 emulation) | GameMaker bytecode VM, native ARM64 |
| Graphics | Vulkan (driver-dependent) | OpenGL ES 2 — works on **any** GPU (Adreno, Mali, PowerVR) |
| Touch controls | custom Undertale profile | built-in on-screen d-pad + buttons |
| Controllers | — | **any physical pad** (Xbox, PlayStation, iPEGA, 8BitDo…) |
| Move / resize on-screen controls | Winlator *Input Controls* | **in-game menu**: *Move controls* (drag them) and *Touch size* (50%–200%) |
| Ghost input (accelerometer) | — | **fixed in v2.1.4** — the tilt sensor is never exposed to the game as a controller |
| Game folder | `/storage/emulated/0/UnderDroid` | `/storage/emulated/0/UnderDroid` (same) |

**Install:** grab `UnderDroid-v2.1.4.apk` from the [official website](https://moonskulleu.github.io/underdroid/) (the download starts right on the site) or from the [Releases page](../../releases). It is signed with the same key as the older builds and has a higher version code, so it installs **right over any previous UnderDroid** — your icon, app name and folder stay exactly the same (leftover Wine data from v1.x can be freed afterwards with *Settings → Storage → Clear data*).

**Game files:** the same folder as before:

```
/storage/emulated/0/UnderDroid
```

Only `data.win` **and the `mus_*.ogg` files** are read (the `.exe` and DLLs are not needed, but leaving them there is harmless). A subfolder works too (`UnderDroid/Undertale/`), and saves go to `UnderDroid/Saves/<game>/`; the runner's log is `gmrunner.log` in the UnderDroid folder.

**First run, step by step:**

1. Install the APK and open **UnderDroid** — Android asks for **All files access**; allow it (that is what lets the app read the folder below).
2. With any file manager, copy the game's files **into this folder** (create the folder first if it does not exist yet):

   ```
   /storage/emulated/0/UnderDroid
   ```

   The folder needs `data.win` (the game itself) and all the `mus_*.ogg` music files, **all together inside it**.
3. Go back to UnderDroid — it finds the game (**Undertale**) and **starts it right away**. With more than one game it shows a list to pick from; with none, it shows these instructions on screen instead.
4. *Optional — physical controller:* pair your pad (Bluetooth or USB) **in gamepad mode** — Xbox, PlayStation, iPEGA, 8BitDo and most others work out of the box. If a pad pairs as a keyboard (some iPEGA modes do), switch it to its gamepad/X-input mode and pair it again. The on-screen controls step aside while a pad is connected.

**What it does:**

- **Straight into the game** — opening the app starts UNDERTALE right away (with one game found; several games show a list to pick from, none shows the instructions above).
- **Pixel on-screen controls** — a d-pad and the three keys **Z / X / C**, each labelled with the key it presses, drawn as the game draws its boxes: white outline, solid black, red when pressed. Their **position and size are yours to set** from the in-game menu (*Move controls* / *Touch size*).
- **Physical controllers** — any pad connected to the phone drives the game: face buttons, d-pad, shoulders and sticks. Games that read the keyboard get the matching keys too (Z/X/C, arrows…), and **Start + Select** opens the in-game menu.
- **Undertale-style menus** — black boxes with a white outline and a red selection, in a pixel font, in the launcher and in the in-game menu alike.
- **In-game menu** — the floating button in the corner (or **Start + Select** on a controller) opens it: on-screen controls (**move them by dragging, resize them**), per-controller button mapping, menu shortcut and **Exit game, which closes the whole app**.
- **Same identity as v1.1** — same package, icon, name and game folder; it installs right over v1.1.

> v1.1 (the Winlator-based build) stays available as the alternative release. The modified runner's source is in [MoonSkulleu/underdroid-native](https://github.com/MoonSkulleu/underdroid-native) (GPL-3.0), and credits for this build are in [Credits](#credits).

## Features (v1.1, Winlator)

- **Auto-launch** — after the one-time setup, opening the app starts UNDERTALE right away. Nothing else is reachable: this port runs Undertale and only Undertale.
- **Fullscreen** — the game fills the screen (aspect ratio preserved, with touch controls overlaid).
- **Custom main menu** — a simple UnderDroid menu (**Play / Settings / Credits**) that replaces the Winlator navigation menu entirely.
- **First-run setup wizard** — asks for all permissions, creates `/storage/emulated/0/UnderDroid`, verifies `UNDERTALE.exe` + `data.win`, and prepares everything automatically (container, shortcut and touch controls).
- **On-screen controls made for Undertale** — D-pad for movement/menu and **Z / X / C** buttons, matching the PC keyboard layout.
- **Exit closes everything** — the in-game **Exit** button shuts down the whole app (it does not drop you back into a Winlator menu).
- **Based on Winlator** — Wine, Box64, Mesa (Turnip/Zink), DXVK, VKD3D and the container system from Winlator.

## Requirements

- Android 8.0 or newer (API 26+), **ARM64 (arm64-v8a)** device — that is virtually every phone and tablet sold in the last years
- Any GPU — the native build renders with **OpenGL ES 2** (only the legacy v1.1/Winlator build needs Vulkan)
- Your own legally obtained copy of UNDERTALE
- Storage permission (requested as soon as the app opens)

> The APK ships a single native architecture (`arm64-v8a`), which is the "universal" build for **all ARM64 Android devices** (Android 8.0+). Old 32-bit-only (armeabi-v7a) and x86/x86_64 devices are not supported (the legacy v1.1 build's Wine/Box64 libraries are also ARM64-only).

## How to use (v1.1, Winlator)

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

The same in both versions:

| Control | Action |
|---|---|
| **D-pad** | Move / navigate menus |
| **Z** | Confirm / interact |
| **X** | Cancel / back (menu) |
| **C** | Extra key (as on PC) |

- **v2.1.4**: the accelerometer is now cut off at the source — SDL is told `SDL_ACCELEROMETER_AS_JOYSTICK=0` before anything starts, so the phone's tilt sensor is **never registered as a joystick** (no "Android Accelerometer" device, no axis events): the character can no longer walk and the menu can no longer slide when you tilt or pick up the phone. This was the player's suggested fix and it is the root-level one; v2.1.3's safeguards (no buttons = not a controller, only an opened controller moves the stick keys/menu) remain as a second line of defense. The log's first line now also states the version (`gmrunner 2.1.4 started`), so every report identifies its build.
- **v2.1.3**: root cause of the *ghost input* found — SDL opens the phone's **accelerometer** as "controller 0", and its tilt (picking the phone up, e.g. to move the on-screen controls) walked the character (`W`/`vk_down` with no press anywhere) and slid the menu selection on its own. A device with **no buttons** is a sensor, not a pad: it is now ignored at startup and when it shows up (`[input] ignoring "Android Accelerometer": no buttons, not a controller`), and both the stick-to-keys path and the menu's stick navigation require an open controller behind the axis. Real pads (Xbox, PlayStation, iPEGA…) are unaffected.
- **v2.1.2**: second pass at the *ghost input* bug. The log now records **every button change** (`[btn]`), **every key change** (`[key]`) and the **stick axes that leave the middle** (`[in] axis`) with their source, and lists the joysticks SDL finds at startup (opened silently until now) — a controller reporting a stick nobody touches (drift) walks the character and slides the menu with no d-pad light, and only these lines can prove it. `gmrunner.log` now **appends across runs** (a stray press is no longer wiped on restart); a key release swallowed by the open menu now still reaches the game; and opening the menu, going to the background or changing a button map releases buttons, keys, the on-screen pad, the stick's keys and every touch slot through one single path, so nothing half-released can be left behind.
- **v2.1.1**: fixes for the *ghost input* bug (buttons pressing by themselves, the menu scrolling on its own): every touch/key now gets logged to `gmrunner.log` so a stray press can be traced, controls are fully released when the app goes to the background (a notification taking the touch away no longer leaves a button stuck), stale finger state is cleared when the menu opens, and the on-screen d-pad ignores out-of-range controls instead of pressing a button from nowhere. The in-game menu is now always the runner's own Undertale-style menu (the Android one could be stripped by the minifier and left the menu red/sliding).
- **v2.1**: physical controllers work out of the box (Xbox, PlayStation, iPEGA, 8BitDo…, in gamepad mode), and the on-screen controls can be **moved** and **resized** from the in-game menu: *Move controls* drags the d-pad or the Z/X/C cluster anywhere on the screen, *Touch size* changes their size from 50% to 200% (arrow left/right, or tap to step up). Everything is saved per game in `gmrunner.ini`.
- **v2.0**: the controls are drawn on screen as pixel boxes, labelled with the keys they press. The **floating button** in the corner — or **Start + Select** on a controller — opens the in-game menu: on-screen controls, per-controller button mapping, menu shortcut and **Exit game** (which closes the whole app).
- **v1.1**: the **Back button** opens the side menu, which contains only **Keyboard**, **Input Controls**, **Settings** and **Exit** (Exit closes the whole app). The controls can be moved, resized or replaced at any time via **Input Controls**; the profile used by the shortcut is `Undertale` (profile id 5).

## Building from source

```bash
# v1.1 (Winlator/Wine build)
# Requirements: JDK 17+, Android SDK (compileSdk 35), NDK 24.0.8215888, CMake 3.22.1
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

```bash
# v2.0 (native build, from https://github.com/MoonSkulleu/underdroid-native, GPL-3.0 —
# a rebranded fork of https://github.com/KliffDesaix/gmrunner)
# Requirements: Android SDK (compileSdk 36), NDK 26.3.11579264, CMake 3.22.1, JDK 17+
git clone https://github.com/MoonSkulleu/underdroid-native.git
cd underdroid-native/third_party && curl -sLO https://github.com/libsdl-org/SDL/releases/download/release-2.32.10/SDL2-2.32.10.tar.gz \
  && tar xzf SDL2-2.32.10.tar.gz && mv SDL2-2.32.10 SDL2 && rm SDL2-2.32.10.tar.gz
echo "sdk.dir=$HOME/Android/Sdk" > ../android/local.properties
cd ../android && ./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

## How it was made

This project was developed with **[OpenCode](https://opencode.ai)**, an open-source AI coding agent, using the **MiMo-V2.6-Flash** AI model — from the initial package rename and setup wizard up to the runtime path-fixing and debugging described below, and later the research into GameMaker runners that led to the **v2.0 native build**.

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

- **[gmrunner](https://github.com/KliffDesaix/gmrunner)** by **KliffDesaix** (GPL-3.0) — the open-source GameMaker `data.win` runner behind the **v2.0 native build**: its VM, graphics (OpenGL ES 2), audio, input and the Android launcher app. The v2.0 APK is a rebranded fork of it — renamed to UnderDroid, re-themed in Undertale's style, with its own on-screen controls and menus; no YoYo Games code is involved.
- **[SDL2](https://github.com/libsdl-org/SDL)** (zlib license) — window, input and audio layer used by gmrunner.
- **[Droidtale](https://github.com/MrPowerGamerBR/Droidtale)** by **MrPowerGamerBR** — the 2015/2016 unofficial Undertale Android wrapper that inspired the native approach (GameMaker runner + your own `data.win`). Nothing was copied from it — it has no license, so it was used purely as inspiration and reference for the idea.
- **[Winlator](https://github.com/brunodev85/winlator)** by **brunodev85** ([winlator.org](https://winlator.org)) — the base application the **v1.1** build is on (LGPL-2.1)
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
- The **v2.0 native build** is a rebranded build of **[gmrunner](https://github.com/KliffDesaix/gmrunner)**, licensed under the **GNU GPL-3.0** (see its [LICENSE](https://github.com/KliffDesaix/gmrunner/blob/main/LICENSE)); the modified source is published at **[MoonSkulleu/underdroid-native](https://github.com/MoonSkulleu/underdroid-native)**, and all license texts are shown inside the app under **Licenses**.
- UNDERTALE © Toby Fox — not included, not affiliated, not licensed.
