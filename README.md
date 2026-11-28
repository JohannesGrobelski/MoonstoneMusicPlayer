# Moonstone Music Player

Moonstone Music Player ist eine Android App um lokale Musikdatein zu durchsuchen und abzuspielen.
Du kannst außerdem Playlists erstellen und managen.

Features:

- Songs darstellen und durchsuchen: Lokale Songs werden in einem Ordnerbaum angezeigt. Man kann auch gezielt nach Titel suchen.
- Playlists: erstelle und verwalte Playlists

# Abhängigkeiten

## benötigte Abhängigkeiten

### 17+ JDK

JDK 17+ wird zur Entwicklung benötigt:
```bash
sudo apt install openjdk-21-jdk
```

## empfohlene Abhängigkeiten

### Android cmdline-tools

Downloade und installiere [Android cmdline-tools](developer.android.com/studio#command-tools):
```bash
mkdir -p ~/Android/Sdk/cmdline-tools
unzip commandlinetools-linux-*.zip -d ~/Android/Sdk/cmdline-tools
mv ~/Android/Sdk/cmdline-tools/cmdline-tools ~/Android/Sdk/cmdline-tools/latest
```

Füge dann die benötigten Entwicklungsvariablen dazu:
```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator
```

Plattformtools installieren:
```bash
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
```

# Installation


```properties
sdk.dir=/home/<NUTZERNAME>/Android/Sdk
```

# Entwicklung

## Gradlew Wrapper

Mit dem gradlew Wrapper lässt sich die App einfach bauen:

| Erklärung | Befehl | 
| --- | --- |
| Verfügbare Tasks anzeigen | ./gradlew tasks |
| Debug-APK bauen (app/build/outputs/apk/debug/) | ./gradlew assembleDebug |
| Bauen und aufs verbundene Gerät installieren | ./gradlew installDebug |
| Lokale Unit-Tests | ./gradlew test |
| Instrumented Tests auf Gerät/Emulator | ./gradlew connectedAndroidTest |
| Lint-Report | ./gradlew lint |
| Build-Ordner löschen | ./gradlew clean |
| Dependency-Baum anzeigen | ./gradlew :app:dependencies |

## ADB

Mit der Android Debug Bridge kann 
| Erklärung | Befehl | 
| --- | --- |
| App installieren aus APK Datei | adb install -r app/build/outputs/apk/debug/app-arm64-v8a-debug.apk | 
| App starten | adb shell am start -n com.example.moonstonemusicplayer/com.example.moonstonemusicplayer.view.MainActivity |
| App stoppen | adb shell am force-stop com.example.moonstonemusicplayer |
| Appdaten löschen | adb shell pm clear com.example.moonstonemusicplayer |
| App deinstallieren | adb uninstall com.example.moonstonemusicplayer | 

| Erklärung | Befehl | 
| --- | --- |
| Logcat nur MMP | adb logcat --pid=$(adb shell pidof -s com.example.moonstonemusicplayer) |
| Logcat nur MMP und Fehler | adb logcat --pid=$(adb shell pidof -s com.example.moonstonemusicplayer) *:E |

Media Befehle:
| Erklärung | Befehl | 
| --- | --- |
| Play/Pause Taste | adb shell input keyevent 85 |



## Licensing

Dieses Projekt hat eine duale Lizenz:

1. Projekt Code:
    - Alle Rechte sind vorbehalten
    - Änderungen und Erweiterungen sind verboten
    - Der Code wird so genutzt wie er geliefert wird
2. Third-Party Abhängigkeiten:
    - Alle Abhängigkeiten behalten ihre originale Lizenzen (MIT und Apache 2.0)
    - Siehe Datei [THIRD_PARTY_LICENSES](./THIRD_PARTY_LICENSES)
