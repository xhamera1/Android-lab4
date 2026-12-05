# Android Lab 4 — Platform Integration

**Karta produktu** (Product Card) is a Kotlin app for the Android programming lab. It uses a single product, **Słuchawki Nova**, to demonstrate services, broadcast receivers, content providers, permissions, and notifications. The app also shows how to use the system photo picker, camera, sharing panel, clipboard, and contact picker. The interface is in Polish.

## Requirements

| Tool or setting | Version or configuration |
|---|---|
| Android Studio | Quail 4 (2026.1.4) or a newer release compatible with AGP 9.4 |
| Android Gradle Plugin | 9.4.1 |
| Gradle | 9.6.0 via the included Wrapper |
| JDK for Gradle | 25, pinned in the daemon configuration |
| Android SDK | Android 17 (API 37.0), SDK Build-Tools 36.0.0, and SDK Platform-Tools |
| Runtime | Android 7.0 (API 24) or later. Use API 33 or later for the notification permission prompt. |
| Recommended demo device | Android Emulator with an API 37 system image and a virtual camera |

Use the **SDK Manager** to install the Android SDK and tools. Use an installed JDK 25 as the Gradle JDK in Android Studio, or set **JAVA_HOME** to it for terminal builds. The project uses AGP's built-in Kotlin support. The first sync needs internet access to download Gradle and dependencies. [Android Studio and AGP compatibility](https://developer.android.com/build/releases/about-agp) · [AGP 9.4 release notes](https://developer.android.com/build/releases/agp-9-4-0-release-notes) · [Built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin)

## Run the app

1. Clone the repository and open its root folder in Android Studio. It contains **settings.gradle.kts**.
2. Let Gradle sync. In **Device Manager**, create and start an API 37 emulator, or connect an Android device with USB debugging enabled.
3. Select the **app** run configuration and your device. Click **Run**. The emulator opens **Karta produktu**.
4. Scroll to **Zdjęcie produktu** for photos and **Udostępnianie** for sharing, clipboard, and SMS.

From the repository root on Windows, use PowerShell.

~~~powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
~~~

On macOS or Linux, run **bash ./gradlew** with the same task names. **installDebug** requires a running emulator or a connected device. The debug APK is written to **app/build/outputs/apk/debug/app-debug.apk**.

## Try the demos

| Button | What to look for |
|---|---|
| **Sprawdź dostępność** | A short service checks the local product. Its broadcast updates the screen to **Produkt dostępny**. Use **tag:ProductCheckService** in Logcat to see the service lifecycle. |
| **Pobierz opis** | The app uses **ContentResolver** to read the description from its private **ProductProvider**. |
| **Pokaż powiadomienie** | On API 33+, Android can ask for notification permission. After granting it, tap the notification in the system panel to reopen the card. Denying permission shows a message on the card. |
| **Wybierz zdjęcie** | The system Photo Picker displays images available on the device. Select one to show it on the card. |
| **Zrób zdjęcie** | The system camera saves a photo through **FileProvider**. Confirm the capture to show it on the card. |
| **Wybierz zdjęcie demo** | Choose any of the four photos packaged with the app. This also works on an emulator with an empty gallery. |
| **Udostępnij kartę** | Choose **Jako tekst** or **Jako plik TXT**. Both open the Android Sharesheet. The TXT option gives the recipient temporary read access to **karta-produktu.txt** through **FileProvider**. |
| **Skopiuj nazwę i cenę** | Paste the copied product name and price into another text field. |
| **Poleć kontaktowi przez SMS** | Pick a contact with a phone number. The messaging app opens a draft with the product details. An empty emulator needs a local test contact, for example **Anna Testowa** at **+1 202 555 0123**. |

Any photo chosen or captured in the app is saved as a private preview and restored when the card reopens. To use the bundled photos with Android's **system Photo Picker**, copy them to the emulator's **Pictures/Lab4** album. One option is to drag the files onto the emulator screen and then move them from **Downloads** to **Pictures/Lab4** using the emulator's **Files** app. [Add files to the Android Emulator](https://developer.android.com/studio/run/emulator-install-add-files)

## Repository layout

| Path | Contents |
|---|---|
| [app/src/main/java/pl/edu/agh/lab4](app/src/main/java/pl/edu/agh/lab4) | Activities, the service and broadcast receiver, content providers, and the notification, photo, and sharing code |
| [app/src/main/res](app/src/main/res) | XML layout, strings, menus, icons, and FileProvider paths |
| [app/src/main/assets/demo-photos](app/src/main/assets/demo-photos) | Bundled photos **krakow.jpg** and **lewy-1.jpg** through **lewy-3.jpg**, loaded from the APK's assets |
| [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml) | Component declarations and notification permission |
| [app/src/test](app/src/test) and [app/src/androidTest](app/src/androidTest) | Local JVM tests and Android instrumented tests |
| [gradle](gradle) | Wrapper, dependency versions, and the Gradle daemon JDK configuration |
| [PLAN-PREZENTACJI.md](PLAN-PREZENTACJI.md) and [Postepy-projektu.md](Postepy-projektu.md) | Lab plan and implementation notes in Polish |

## Run the checks

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
~~~

Run the second command with an emulator or device connected. The instrumented tests cover the card, broadcast delivery, provider queries, notifications, sharing, and saving and restoring both a camera file and the bundled photos. The notification test grants notification permission to **Karta produktu**. Use a fresh installation to demonstrate the first-run permission dialog.
