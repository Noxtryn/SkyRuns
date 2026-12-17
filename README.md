# Skyruns

**Teamarbeit** · [Aufgabenteilung, Synchronisierung und gemeinsame Abnahme](docs/TEAM.md)

Skyruns ist eine eigenständige Fabric-Clientmod für Dungeons und Kuudra. Öffne die Einstellungen im Spiel mit `/skyruns`.

**Neu im Team?** Gib deiner KI den [Startprompt](docs/STARTPROMPT.md). Für den Rechner gibt es eine [Einrichtungsanleitung](docs/SETUP.md) und für die Entwicklung den [Modulkatalog mit Quellpfaden](docs/MODULES.md).

## Installation

1. Verwende Java 25 und Fabric Loader ab 0.20.1.
2. Installiere Fabric API passend zu Minecraft **26.2** oder **26.3** und Fabric Language Kotlin ab **1.14.4+kotlin.2.5.0**.
3. Lege genau eine passende Skyruns-JAR in den Mods-Ordner. Entferne eine separat installierte DungeonMod aus dieser Instanz, da die Module bereits enthalten sind. SkyGlass bleibt optional.

## DungeonMod-Integration

Die Version 0.4.0 integriert 69 konfigurierbare Module aus dem bereitgestellten DungeonMod-Quellstand in sechs Gruppen. In der Sidebar nach unten scrollen oder mit **Strg+F** suchen. Aktivierung, Tasten, Texte, Schalter, Farbauswahl und numerische Werte laufen über die Skyruns-Einstellungen. **Advanced** öffnet die ursprünglichen Modulpanels. Der HUD-Editor und Spezialbildschirme behalten ihre eigene Bedienung.

| Modulgruppe | Beispiele |
| --- | --- |
| Exploration | Dungeon Map, Puzzle Solvers, Secrets Counter, Croesus, Party Finder, Waypoints |
| Bosses | Simon Says, Wither Dragons, Livid, Relics und Timer |
| Terminals | Solver, Simulator, Status, Zeiten und Sounds |
| Kuudra tools | Supply Helper, Build Helper, Fresh Tools, Tracker, No Pre |
| Rendering | Kamera, HUD, Spieleranzeige und Markierungen |
| Utilities | Splits, Tastenbelegungen, Chat und Inventar |

Einige optionale Module können Chatnachrichten oder Spielbefehle senden oder Markierungen durch Blöcke anzeigen. Prüfe vor dem Aktivieren die Einstellungen und die Regeln des Servers. Die Offline-Tests belegen keine Freigabe für Hypixel.

### Dungeon-Map und Bossphasen

Unter **Exploration → Dungeon Map** aktiviert **Highlight Current Room** standardmäßig die Umrandung der aktuellen Raumfelder. Die Farbe ist über **Current Room Outline** einstellbar. Bei unbekannter Secret-Zahl bleibt ein Fragezeichen sichtbar. Grüne Haken zählen als vollständig.

Mit **Disable in Boss** und **Boss Phase Card** zeigt SkyRuns am Kartenplatz die erkannte Bossphase und ihre Laufzeit. Die Karte muss als Modul aktiviert sein. Die Bossanzeige ist standardmäßig aus. Wenn **Splits** für Dungeons aktiv ist, hat dessen Anzeige Vorrang. Beim späteren Einstieg beginnt die Messung mit der nächsten erkannten Phasenmeldung. In M7 folgt auf Necron der Wither King.

### Truhen und Preise

Unter **Exploration → Croesus** und **Kuudra tools → Vesuvius** zeigt **Price cache** die Zahl der geladenen Preise. Wer externe Preisabfragen nutzen möchte, aktiviert **Community → Module network access** und wählt bei Croesus **Refresh Prices**. Danach das Truhenmenü erneut öffnen. Die Preise basieren auf Sieben-Tage-Durchschnittswerten.

In der Croesus-Vorschau bedeutet **?** einen fehlenden Einzelpreis. Bei unbekannten Kosten oder fehlenden Preisen erscheint **Profit unavailable**. Solche Vorschauen erhalten keine Gewinnmarkierung. Die Warnung für ungeöffnete Truhen erscheint beim Erreichen der eingestellten Grenze. Der Wert 0 schaltet sie aus.

## Einstellungen

| Bereich | Seiten und Funktionen |
| --- | --- |
| <img src="src/main/resources/assets/skyruns/textures/gui/dungeons.png" width="38" alt=""> Dungeons | **Runs** zeigt Floor und Eintritte. **Progress** steuert Fortschritt und Team-Score. **Helpers** enthält Terminals und Spirit Leap. |
| <img src="src/main/resources/assets/skyruns/textures/gui/kuudra.png" width="38" alt=""> Kuudra | **Kuudra** zeigt Tier und Eintritte. **Phases** steuert Wellen und den vom Server angezeigten Countdown. |
| General, HUD | Erkennung, Sitzungszähler, Laufzeit, FPS, Seite und vertikaler Abstand |
| Appearance | Glassy, Classic, Akzentfarben, Transparenz, Hintergrund und Animationen |
| Profiles | Einstellungsprofile erstellen, umbenennen, einfärben und wechseln |
| Community, AI | Anzeigename, optionaler Onlinestatus und Eingabe für den Assistenten |

Mit **Strg+F** suchst du nach einer Einstellung. **Esc** schließt zuerst die Suche und danach das Menü. In Glassy erscheinen die neuen farbigen Aktivitätsicons. Classic verwendet die monochromen SkyGlass-Symbole.

## Projektaufteilung

SkyGlass betreut allgemeines SkyBlock, darunter Marktpreise, Welten, das allgemeine HUD und die Rennen im Dungeon Hub. Skyruns betreut Runs in den Katakomben und in Kuudras Höhle. Beide Projekte bauen unabhängig. Der Code für Glassy, Classic, UI und Dungeon-Anzeigen basiert auf [SkyGlass 6662b4e](https://github.com/Noxtryn/SkyGlass/tree/6662b4e) unter MIT. Änderungen am UI-Kern müssen zwischen den Repos abgeglichen werden.

| Funktion | Allein | Mit SkyGlass 5.6 | Mit SkyGlass ab Split |
|---|---|---|---|
| Sitzungszähler, Profil, Themes | Skyruns | Skyruns | Skyruns |
| Timer, Terminals, Spirit Leap | Skyruns | SkyGlass | Skyruns |
| FPS | Skyruns | SkyGlass | SkyGlass |

Fabric prüft beim Start die Mod-ID und den Metadaten-Schlüssel `skyruns_split`. Die Erkennung verändert keine SkyGlass-Einstellungen. Terminal- und Leap-Hilfen müssen separat aktiviert werden. Sie setzen die Run-Erkennung voraus. Die Sitzung zählt Eintritte anhand englischer Sidebar-Zeilen. **Confirmed wins** zählt je erkanntem Run höchstens eine passende Abschlussmeldung. Dabei stoppt der lokale Timer. Fehlende Meldungen werden nicht als Niederlagen gewertet. Ein Verbindungswechsel kann einen neuen Eintritt auslösen. Die einfachen Skyruns-Hilfen setzen Markierungen. Aktivierte Terminal- und Leap-Module übernehmen die jeweilige Anzeige.

## Entwicklung

- `./gradlew build -Pmc=26.2`
- `./gradlew build -Pmc=26.3`
- `python3 -m unittest discover -s server`

Die [Architektur](docs/ARCHITECTURE.md) beschreibt die Zuständigkeiten und Erweiterungspunkte. Beide Builds verwenden dieselben Quellen und Tests. Anpassungen für Rendering, Eingabe, Partikel, Mixins und Zugriff auf Minecraft-Klassen liegen unter src/mc26.2 und src/mc26.3. Beide Artefakte vor jedem Release prüfen. Der Workflow baut beide unabhängig. Die Icons liegen in src/main/resources/assets/skyruns, das Fabric-Icon ist die Glassy-Variante.

Die ergänzten Quellen basieren auf dem bereitgestellten DungeonMod 0.7.6 von odtheking. [BSD-3-Clause](src/main/resources/LICENSE-DungeonMod.txt) und [Herkunftshinweis](src/main/resources/NOTICE-DungeonMod.txt) sind in den JARs enthalten.

## Profil und Cloud

Die Module speichern ihre Einstellungen unter `config/skyruns/modules/`. Diese Einstellungen gelten für alle lokalen Einstellungsprofile. Das bisherige Verzeichnis `config/dungeonmod/` wird nicht importiert oder geändert.

**Module network access** in Community ist ein separater, standardmäßig ausgeschalteter Schalter. Er erlaubt den portierten Funktionen externe Preis- und Profilabfragen, optionalen WebSocket-Abgleich von Räumen und Terminalfortschritt sowie URL-Importe. Dabei können Spielername, UUID, Lobby-ID, Raumdaten und angefragte Inhalte an Drittanbieter gehen. Bei abgeschaltetem Zugriff stehen externe Preise und Daten nicht verlässlich zur Verfügung. Chat- und Spielbefehle werden separat über die jeweilige Modulfunktion gesteuert.


`config/skyruns/config.json` enthält nur Skyruns-Einstellungen. Der lokale Anzeigename ändert weder den Minecraft-Namen noch das SkyGlass-Profil. Die Cloud ist standardmäßig aus. Für den lokalen Test `python3 server/presence.py` starten, nach dem ersten Speichern bei geschlossenem Spiel `endpoint` auf `http://127.0.0.1:8787` setzen und im Profil die Cloud aktivieren.

Der Client sendet einmal pro Minute eine zufällige Installations-ID und den Anzeigenamen an POST /v1/status. Der Entwicklungsserver zählt pro ID einmal in einem Zeitfenster von 150 Sekunden. Inaktive Einträge werden beim nächsten Aufruf entfernt. Die Daten bleiben im Arbeitsspeicher. Es gibt keine öffentliche Nutzerliste. Vor einem öffentlichen Betrieb sind Authentisierung, Missbrauchsschutz, Löschkonzept und HTTPS erforderlich.

Der Assistent hat eine Eingabemaske und einen asynchronen Client für POST /v1/chat mit dem Feld question und dem erwarteten Antwortfeld answer. Der lokale Server antwortet mit 503. Ein KI-Dienst ist noch nicht angebunden. SkyGlass nutzt zusätzlich signierte Anfragen, Streaming und Kontingente. Keine SkyGlass-Zugangsdaten oder privaten Inhalte übernehmen.

## Nächste Schritte vor Freigabe

1. Beide Versionen mit echten Hypixel-Sidebars und jeweils allein, mit installiertem SkyGlass 5.6 und mit dem Split-Build testen. Die erkannten Werte mit Live-Daten vergleichen und die Siegmeldungen mit weiteren Beispielen prüfen.
2. Three Weirdos, Croesus, die Karte und die einzelnen Bossphasen mit echten Runs prüfen. Die SkyGlass-Trennung separat testen.
3. Übrige allgemeine Funktionen einzeln auf Überschneidungen prüfen, insbesondere HUD-Editor, Profile, Nutzeranzeige, Chat und KI. Die getrennten Profile und Zähler beibehalten.
4. Signierten Skyruns-Dienst konfigurieren und die Kompatibilität der beiden Clients prüfen.
