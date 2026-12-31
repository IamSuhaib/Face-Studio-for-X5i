<p align="center"><img src="docs/icon.png" width="112" alt=""></p>

# X5i Face Studio

<p align="center"><a href="https://github.com/IamSuhaib/Face-Studio-for-X5i/releases/latest/download/X5i-Face-Studio-1.0.0.apk"><img src="https://img.shields.io/badge/Download_APK-e5243b?style=for-the-badge&logo=android&logoColor=white" height="44" alt="Download APK"></a></p>

Android app to design watch faces for the **HONOR Watch X5i** on the phone and send them to the watch over Bluetooth. No developer account and no computer needed.

<p align="center"><img src="docs/faces.png" width="620" alt="The watch faces that come with the app"></p>

Based on [Windch](https://github.com/Aidem12/Windch) by Aidem12, which was made for the HONOR Choice Watch 2i. This version adds the X5i's own file format and an English interface.

> Personal project, not affiliated with or endorsed by HONOR or the author of Windch. "HONOR" is only used to say which watch it works with. Testing has been limited to a single watch and phone. Use it at your own risk.

## What it does

- **32 faces to start from**, digital and analog. Change them, reset one to how it came, or bring back the ones you deleted.
- **Editor**: drag each part to move it and pinch to resize it. The background can be a photo, a color, a gradient or a drawing.
- **Parts**: time in digits, with hands or both; weekday, date, seconds, AM/PM, weather, battery, steps, calories, distance, heart rate, oxygen, stress, and the percentage of your step and calorie goals.
- **Corner line**: battery, steps, calories and goals can be a line that bends around a corner of the screen and fills up.
- **Depth**: the time can go behind the subject of a photo.
- **Nothing is saved until you tap Save**, and the app asks before you leave with unsaved changes.
- **On the watch**: see the faces stored on it, switch between them, or delete downloaded ones.

The health, notifications, music, alarms, weather and workout screens come from Windch. **They have not been checked on the X5i.**

### Limits

- Each face you send replaces the last one sent from this app. The others on the watch are left alone.
- The watch holds 5 downloaded faces. If it is full, delete one first.
- Faces can't be copied from the watch to the phone.
- File size is limited to about 493 KB, the largest X5i face seen.

## Install

Android 9 or later. Download the APK from [Releases](https://github.com/IamSuhaib/Face-Studio-for-X5i/releases/latest).

1. Pair the watch with the phone through HONOR Health, as usual.
2. Open the APK on the phone and allow the installation. Play Protect may block it, because the app asks to read notifications and doesn't come from a store. If so, install it from a computer with USB debugging: `adb install -r X5i-Face-Studio-1.0.0.apk`.
3. The watch talks to one app at a time. Before sending a face, close HONOR Health with **Force stop**; the app takes you to that screen.

## Building from source

This section is for developers; it is not needed to use the app. Building requires JDK 17 and the Android SDK:

```
./gradlew :app:assembleCompletaDebug
./gradlew :app:testCompletaDebugUnitTest
```

A self-built APK is signed with a different key from the released one, so Android will not install one over the other. Uninstalling first deletes the saved faces.

On Windows, if the project's path is too long for the Android tools, `bash build.sh` (Git Bash) copies it to a short folder and builds it there. The flavor `completa` can pass notifications on to the watch; `sinAvisos` leaves that out.

The code keeps Windch's package name, `io.github.aidem12.caratulas`, and some of its Spanish names. The app itself installs as `io.github.iamsuhaib.x5ifacestudio`, so both can be on the same phone.

## Privacy

Designs, health and watch data stay on the phone. The internet is used for the weather of the city you choose (Open-Meteo), and Google's photo recognizer may send its own statistics.

## The file format

[docs/X5I-FORMAT.md](docs/X5I-FORMAT.md) describes the X5i's face files. `tools/x5i_view.py` draws one from its bytes, with code separate from the app.

## Credits

- [Windch](https://github.com/Aidem12/Windch) by Aidem12: the app this one is built on, itself based on [WavesApp](https://github.com/Aidem12/WavesApp).
- The Honor/Huawei Link protocol and the authentication constant are known thanks to [Gadgetbridge](https://codeberg.org/Freeyourgadget/Gadgetbridge) (AGPL).
- The `5AA53412` face format, with help from [openmemeband](https://github.com/TouchTechClub/openmemeband) and [band10-toolkit](https://github.com/utsabfdahal/band10-toolkit).
- Weather: [Open-Meteo](https://open-meteo.com/).

BSD 3-Clause license, see [LICENSE](LICENSE). The Pip-Boy face of Windch is not included, as its pictures belong to Bethesda.
