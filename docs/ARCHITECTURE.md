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

SkyGlass markiert die Trennung über den Fabric-Metadatenschlüssel `skyruns_split`. Vor einer gemeinsamen Veröffentlichung einmal ohne SkyGlass, mit der vorherigen Version und mit der getrennten Version starten. Kontrollieren, dass kein HUD zweimal erscheint. Den gemeinsamen Quellstand für beide Minecraft-Versionen bauen und beide Artefakte testen. Änderungen an den beiden QuadBatch-Dateien zusammen prüfen.

## Nächste Ausbauschritte

- Echte, anonymisierte Sidebar-Beispiele für F1–F7, M1–M7 und T1–T5 als Regressionstests sammeln.
- Siege, Abbrüche und reine Eintritte getrennt auswerten. Bis zur sicheren Erkennung zählt die Sitzung ausschließlich Eintritte.
- Truhenbewertung, Three Weirdos und den KI-Dienst jeweils als unabhängige Erweiterung integrieren.
