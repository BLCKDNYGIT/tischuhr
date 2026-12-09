# iOS-Hülle

Der gesamte App-Code liegt im Modul `shared` (Kotlin/Compose Multiplatform).
Hier liegen nur die zwei Swift-Dateien, die ihn in eine iOS-App einbetten.

Sobald ein Mac mit Xcode da ist:

1. In Xcode ein neues Projekt anlegen: *iOS App*, Name `Tischuhr`, Interface *SwiftUI*, in diesem Ordner (`iosApp/`).
2. Die erzeugten `…App.swift` und `ContentView.swift` durch die Dateien aus `iosApp/iosApp/` ersetzen.
3. Unter *Build Phases* eine *Run Script Phase* vor *Compile Sources* einfügen:
   ```sh
   cd "$SRCROOT/.."
   ./gradlew :shared:embedAndSignAppleFrameworkForXcode
   ```
4. Unter *Build Settings* → *Framework Search Paths*: `$(SRCROOT)/../shared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`
   und *Other Linker Flags*: `-framework Shared`. *User Script Sandboxing* auf *No*.
5. Gerät auswählen und starten.

Alternativ geht es schneller mit dem Kotlin-Multiplatform-Plugin für Android Studio / IntelliJ auf dem Mac,
das die Xcode-Anbindung automatisch einrichtet.
