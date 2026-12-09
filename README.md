# Tischuhr

Minimalistische Vollbild-Uhr für Android (iOS vorbereitet), gebaut mit Kotlin Multiplatform und Compose Multiplatform.

- Uhrzeit füllt das Display, passt sich an Smartphone, Tablet, Foldable, Splitscreen und Drehen an
- Datum und Akkustand zuschaltbar, Sekunden und 12/24 h umschaltbar
- Graustufen in Hell und Dunkel, oder Android-Systemfarben (Material You, ab Android 12)
- Einbrennschutz: Anzeige wandert jede Minute leicht, im Dunkelmodus reines Schwarz
- Bildschirm bleibt an (abschaltbar), echtes Vollbild
- Als Bildschirmschoner nutzbar: *Einstellungen → Display → Bildschirmschoner → Tischuhr*
- Antippen öffnet die Einstellungen (Smartphone: Blatt von unten, Tablet: Seitenpanel)

## Bauen

Voraussetzungen: JDK 21, Android SDK mit Plattform `android-37.2`.

```sh
./gradlew :androidApp:assembleProRelease   # APK: androidApp/build/outputs/apk/pro/release/
./gradlew :shared:testAndroidHostTest      # Logik-Tests
./gradlew :androidApp:testProDebugUnitTest # Screenshots: androidApp/build/screenshots/
```

Die Release-APK ist für den Eigengebrauch mit dem Debug-Schlüssel signiert. Für eine Veröffentlichung im
Play Store braucht es später einen eigenen Signaturschlüssel.

Jeder Push auf `main` baut die APK auch über GitHub Actions (Reiter *Actions* → letzter Lauf → *tischuhr-pro-apk*).

## Aufbau

```
shared/src/commonMain   Gemeinsamer Code: Uhr, Layout, Einstellungen, Theme-System
shared/src/androidMain  Akku, Bildschirm anlassen, Material You
shared/src/iosMain      Akku, Bildschirm anlassen, Einstieg für iOS
androidApp/             Android-App: Activity, Bildschirmschoner, Icon
iosApp/                 Swift-Hülle für iOS (siehe iosApp/README.md)
```

## Farbschemata

Die Oberfläche kennt nur `ClockColorScheme` (Hintergrund, Uhrzeit, Nebentext, Akzent für hell und dunkel)
und holt es über einen `ColorSchemeProvider` aus der `ThemeRegistry`. Neue Quellen werden dort ergänzt.

Die mitgelieferten Graustufen sind bereits im Dateiformat für eigene Schemata definiert
(`theme/BuiltInSchemes.kt`, Parser in `theme/ColorSchemeJson.kt`):

```json
{
  "formatVersion": 1,
  "id": "nachtblau",
  "name": "Nachtblau",
  "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
  "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#6FA3DB" }
}
```

Für eine spätere Version fehlt nur noch ein `JsonFileSchemeProvider` mit Import-Dialog.
