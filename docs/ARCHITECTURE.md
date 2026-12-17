# Skyruns entwickeln

Alle Java-Pfade starten unter `src/main/java/dev/skyruns`. Die Mod benötigt keine SkyGlass-JAR zum Bauen.

## Vom Scoreboard zum HUD

1. **Skyruns** liest alle zehn Client-Ticks die sichtbaren Zeilen einer SKYBLOCK-Sidebar. Die Erkennung läuft lokal.
2. **run/RunBoard** wandelt die Zeilen in einen unveränderlichen Zustand um. Fehlende Angaben bleiben leer. Bezeichnungen wie „Kuudra Teeth“ allein lösen keinen Run aus.
3. **Runs** verwaltet Eintritte und Laufzeit. Vier fehlende Messungen beenden den aktuellen Run. Ein Wechsel zwischen zwei bekannten Floors oder Tiers startet sofort einen neuen Run.
4. **run/RunHud** zeichnet nur aktivierte Daten. Die angezeigte Zeit beginnt bei der lokalen Erkennung. Verzögerte Sidebar-Daten und Reconnects können von der Serverzeit abweichen.
5. **mixin/SlotMixin** reicht nur aktive Katakomben-Menüs an **dungeon/Terminals** und **dungeon/LeapOverlay** weiter. Die Helfer zeichnen Hinweise.

## Wo Änderungen hingehören

| Vorhaben | Dateien | Test |
| --- | --- | --- |
| Neues Dungeon- oder Kuudra-Feld | run/RunBoard, config/GlassConfig, settings/RunPages, run/RunHud | RunTest mit vorhandenen und fehlenden Daten |
| Weitere Seite | settings/RunPages für Aktivitäten, settings/Catalog für allgemeine Funktionen | Sidebar, Strg+F, schmale Fenster, beide Themes |
| Designänderung | gui/Glass, gui/Theme, ui/Controls und ui/Motion | Gleiche Abstände und Lesbarkeit auf beiden Versionen |
| Profiloption | config/GlassConfig und config/Profiles | Wechsel zwischen Main und Kopie, Cloud-Einwilligung unverändert |
| Online-Dienst | Cloud und server/ | Offline-Modus, doppelte Installations-ID, Ablauf, Verbindungsfehler |

Die neue Einstellung wird über eine echte Funktion freigeschaltet. Für vorbereitete Funktionen ohne Dienst bleibt der Zustand sichtbar. Identität, Installations-ID, Endpunkt und Cloud-Einwilligung sind profilübergreifend innerhalb von Skyruns und getrennt von SkyGlass.

## Übergabe zwischen den beiden Projekten

SkyGlass markiert die Trennung über den Fabric-Metadatenschlüssel `skyruns_split`. Die Entwickler testen manuell ohne SkyGlass, mit der vorherigen Version und mit der getrennten Version. Kontrollieren, dass kein HUD zweimal erscheint. Den gemeinsamen Quellstand für beide Minecraft-Versionen bauen und beide Artefakte testen. Änderungen an den beiden QuadBatch-Dateien zusammen prüfen.

## Nächste Ausbauschritte

- Echte, anonymisierte Sidebar-Beispiele für F1–F7, M1–M7 und T1–T5 als Regressionstests sammeln.
- Siege, Abbrüche und reine Eintritte getrennt auswerten. Der Zähler wertet nur eindeutige Abschlussmeldungen im aktiven Modus als Sieg. Einträge ohne Bestätigung bleiben offen.
- Croesus und Three Weirdos manuell prüfen und den KI-Dienst unabhängig anbinden.

## Modulschicht ab 0.4.0

Die [69 Moduldateien](MODULES.md) stammen aus der bereitgestellten DungeonMod 0.7.6. Das Kotlin-Paket unter `src/main/kotlin/com/odtheking/dungeonmod` bleibt zur Nachvollziehbarkeit erhalten. Es ist Bestandteil derselben Skyruns-JAR. Die Mod-ID ist skyruns. Ein paralleler Start mit der alten DungeonMod wird wegen identischer Klassen und Mixins blockiert.

- **DungeonCore** initialisiert die Ereignisse, Befehle und Renderer. **features/ModuleManager** führt das Modulregister. Testmodule sind in normalen Spielinstanzen ausgeblendet.
- **settings/ModulePages** übersetzt die registrierten Einstellungen in Skyruns-Optionen. Schalter, Menüwerte, Slider, Farben, Tasten, Texte und HUD-Optionen referenzieren das Modul direkt. Die integrierte Suche läuft auch über Unterseiten. Für komplexe Editoren bleiben die ursprünglichen Panels erreichbar.
- **config/ModuleConfig** speichert unter config/skyruns/modules. Änderungen an dieser Datei gehören nicht in Git. Skyruns-Profile teilen sich diese Modulwerte. Beim Testen eines Profilwechsels kontrollieren, dass die getrennten Cloud-Einwilligungen unverändert bleiben.
- **ModulePages.delegated** beschreibt Überschneidungen mit SkyGlass. **SlotMixin** lässt den erweiterten Terminal- und Leap-Modulen Vorrang. Die FPS-Anzeige weicht dem Performance-HUD.
- **src/mc26.2** und **src/mc26.3** enthalten die technischen Varianten für Grafik, Eingabe, Drachenpartikel und Mixins. Gradle übersetzt die Shader-Imports für 26.2. Bei Renderänderungen auf beiden Versionen auch das Ressourcenlog prüfen.
- Der Entwicklerbefehl der Vorlage, automatische Entwicklerprofilübertragung, DevAuth und die Abschaltung der Signaturprüfung wurden ausgelassen. Die eigene GitHub-Anmeldung gehört nur auf den jeweiligen Rechner.

### Prüfreihenfolge

Automatisch beide Versionen bauen und die JARs prüfen. Nur die Entwickler testen manuell je Version mit und ohne SkyGlass den Start, die Suche, einen Modulwechsel, die Tastenzuweisung und die Speicherung nach einem Neustart. Für Hypixel-Tests einzelne Module bewusst einschalten. Ein Menütest allein bestätigt weder Serverdaten noch Preisquellen, externe Dienste oder vollständige Solver-Funktion.

## Zwischenzeiten

DungeonMods SplitsManager erkennt die Meldungen und versorgt sowohl das ausführliche Splits-Modul als auch die optionale kompakte Phasenanzeige im RunHud. SplitTimeline verarbeitet die Reihenfolge und berechnet lokale Zeiten und Server-Ticks. Bei fehlenden Grenzen bleibt ein Abschnitt bei null und erhält keinen Rekord. Die Gesamtdauer braucht die erste Meldung. Die Sitzungszeit in Runs beginnt unabhängig davon bei der Sidebar-Erkennung. SplitTest prüft die Berechnung ohne Spielstart mit den Kuudra-Mustern des Moduls.
