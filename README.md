# Bypass Toggle

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-26-blue)
![Root](https://img.shields.io/badge/requires-root-red)

A small 1x1 Android home-screen widget that turns **bypass charging** on and off on rooted Samsung phones.

With bypass charging (Samsung calls it "slate mode") on, the phone runs straight off the charger and the battery does not charge. This is handy for long gaming sessions, or for a phone that stays plugged in all the time, because the battery stays cooler and wears out more slowly.

## Features

- **One tap**: tap the widget to turn bypass charging on or off.
- **Shows the real state**: after each tap the widget reads the value back from the kernel, so the icon always matches what the phone is actually doing.
- **Looks like an app icon**: the widget matches a One UI app icon (squircle icon and launcher-style label), so it fits in with your other icons.
  - **On**: orange squircle with a white bolt
  - **Off**: plain white bolt
- **No background polling**: the widget only reads the state when you tap it or when the launcher starts it, so Magisk does not show a root toast every 30 minutes.
- **Tiny**: one Kotlin file, no libraries, no Activity.

## How it works

The widget writes to a Samsung kernel flag through `su`:

```
/sys/class/power_supply/battery/batt_slate_mode
```

| Value | Meaning                                         |
| ----- | ----------------------------------------------- |
| `0`   | Normal charging                                 |
| `1`   | Bypass charging (phone runs off the charger)    |

The toggle and the read-back run in one root shell command, so the icon always shows the real kernel value. Root commands run off the main thread, so a slow Magisk prompt cannot freeze the launcher.

## Requirements

- A **rooted** Samsung device whose kernel has `batt_slate_mode` (tested on a Galaxy A14, SM-A146B)
- create a pullrequest or contact me to add your device in the this list if you tested on it
- Root access through Magisk or another `su` provider
- Android 8.0 (API 26) or later

> [!WARNING]
> The flag goes back to `0` after a reboot. If a boot script or Magisk module also writes to `batt_slate_mode`, it can override the widget.

## Building

### Prerequisites

- JDK 17
- Android SDK with platform 37
- Gradle 9.x (the project has no Gradle wrapper)

### Steps

1. Clone the repository:

   ```bash
   git clone <repo-url>
   cd bypass_toggle
   ```

2. Create a `local.properties` file that points to your Android SDK:

   ```properties
   sdk.dir=/path/to/android-sdk
   ```

3. Build the debug APK:

   ```bash
   gradle :app:assembleDebug
   ```

   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Installation

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then:

1. Long-press the home screen and open **Widgets**.
2. Find **Bypass charging** and add it to your home screen.
3. Tap the widget, then grant root access when Magisk asks.

## Testing from the command line

Send the toggle broadcast without tapping the widget, then read the current state:

```bash
adb shell 'su -c "am broadcast -n dev.thegreat.bypass/.BypassWidget -a dev.thegreat.bypass.TOGGLE"'
adb shell 'su -c "cat /sys/class/power_supply/battery/batt_slate_mode"'
```

## Project structure

```
bypass_toggle/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── kotlin/dev/thegreat/bypass/
│       │   └── BypassWidget.kt      # Widget provider: root toggle and redraw
│       └── res/
│           ├── drawable/
│           │   ├── ic_on.xml        # Orange squircle and bolt (on)
│           │   └── ic_off.xml       # Plain bolt (off)
│           ├── layout/widget.xml    # Icon and label layout
│           ├── values/strings.xml
│           └── xml/widget_info.xml  # 1x1 widget settings
├── scripts/env.sh                   # Optional local build environment
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Contributing

This is a one-off vibe coded project, if you would like to add more feature please create an pull request but don't expect it will be merged.
You can always fork it.

## License

Copyright (C) 2026 [TheGreat999](https://github.com/TheGreat999)

Released under the [GNU Lesser General Public License v2.1 or later](LICENSE) (`LGPL-2.1-or-later`).

You are free to use, study, share and modify this software, including in commercial work. If you distribute a modified version of Bypass Toggle itself, you must release those changes under the same license and keep the copyright notice, so credit stays with the original author.

## Disclaimer

This is a full AI generated project.

This app changes a kernel power setting with root access. Use it at your own risk. Charging behavior depends on the device and the kernel, and the author is not responsible for any damage to your device or battery.

This is an unofficial project and is not affiliated with or endorsed by Samsung. "Samsung", "Galaxy" and "One UI" are trademarks of Samsung Electronics Co., Ltd.
