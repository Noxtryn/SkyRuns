# Gemeinsam an SkyRuns arbeiten

[Repository](https://github.com/Noxtryn/SkyRuns) · [Aufgaben](https://github.com/Noxtryn/SkyRuns/issues) · [Reviews](https://github.com/Noxtryn/SkyRuns/pulls) · [Builds](https://github.com/Noxtryn/SkyRuns/actions) · [Releases](https://github.com/Noxtryn/SkyRuns/releases)

## Erster Tag auf dem zweiten Rechner

1. Noxtryn prüft die Einladung. Der zweite Entwickler nimmt sie mit seinem eigenen Konto an und folgt [SETUP.md](SETUP.md). Für seine KI ist [STARTPROMPT.md](STARTPROMPT.md) vorgesehen. GitHub-Anmeldung, Git-Autor und Zugriff des KI-Connectors jeweils getrennt prüfen.
2. Beide bauen denselben Commit und vergleichen die Ausgabe von `git rev-parse HEAD`. Für den ersten Beitrag ein kleines Issue auswählen. Nach einem Push-Auftrag einen eigenen Branch hochladen und einen Pull Request zur Prüfung öffnen. Damit sind Schreibzugriff und beide CI-Jobs überprüfbar. Kein Test-Release erforderlich.
3. Der zweite Entwickler betreut DungeonMod-Module, Runs, Kuudra, Tests und die SkyRuns-Dokumentation. Noxtryn betreut SkyGlass und prüft Änderungen an geteiltem Design, Mod-Erkennung und Überschneidungen. Bei gemeinsamen Änderungen je Repo ein verlinktes Issue führen. Keine private SkyGlass-JAR voraussetzen.

## Pro Aufgabe

- Im Issue eine Person, Ziel, betroffene Dateien und Abnahmekriterien festhalten. Bei paralleler Arbeit die Aufteilung vor Änderungen an ModulePages, RunPages, Config und Workflows klären.
- Vom Repo aus unter Linux/macOS `python3 tools/team_sync.py`, unter Windows `py -3 tools/team_sync.py` ausführen. Python ab 3.9. Das Werkzeug aktualisiert nur einen sauberen main mit Upstream origin/main per Fast-Forward. Code 2 bedeutet nur abgerufen. Bei anderen Fehlern Ursache prüfen. Es gibt keinen Hintergrunddienst.
- Bei paralleler Arbeit vom aktuellen origin/main je einen Branch anlegen, etwa `git switch -c feature/42-kuudra origin/main`. Vorhandene Änderungen zuerst ihrem ursprünglichen Auftrag zuordnen. Für einen fremden Branch nach Fetch einmal `git switch --track origin/feature/42-kuudra` in einem sauberen Klon verwenden.
- Vor Push erneut abrufen. Auf dem Arbeitsbranch `git log --left-right --oneline HEAD...origin/main` und den Upstream prüfen. Fremde Commits lesen, im sauberen Branch integrieren, Konflikte gemeinsam lösen und alle Prüfungen erneut durchführen. Keine erzwungenen Pushes.
- Beim Auftrag „Push“ nur beauftragte Dateien stagen, `git diff --cached --check` und den Inhalt prüfen, committen und mit `git push -u origin HEAD` veröffentlichen. Remote-SHA und Actions abgleichen. Für parallele Änderungen PR mit der Vorlage öffnen, Review durch den anderen Entwickler. Nach dem Merge beide main-Kopien aktualisieren.
- Bei Rechnerwechsel Issue oder PR mit Branch, SHA, Teststand, offenen Punkten und nächstem Schritt aktualisieren. Ungepushte Arbeit bleibt lokal. Keine Tokens, Nutzerdaten oder private Konfigurationen weitergeben.

## Nächste gemeinsame Abnahmen

| Paket | Zweiter Entwickler | Noxtryn | Erfolgskriterium |
| --- | --- | --- | --- |
| Phasen und Siege | F7, M7 und T5 mit fehlender Meldung prüfen | Wechsel zwischen HUD und Splits prüfen | Ein Sieg, keine doppelten Zeiten, unbekannte Abschnitte ohne Rekord |
| Puzzle und Beute | Three Weirdos, Croesus, Karte mit anonymisierten Beispielen | Abgleich mit Legacy-SkyGlass | Korrekte Hinweise, keine doppelten Overlays |
| Profile und Cloud | Einstellungen nach Neustart und Profilwechsel prüfen | Getrennte IDs, Zähler und Einwilligungen prüfen | Keine Übernahme von SkyGlass-Daten, externe Module standardmäßig offline |
| Veröffentlichung | Beide Artefakte manuell prüfen | CI und Release-Inhalt gegenprüfen | Beide JARs und SHA256SUMS gehören zum selben Tag |

Spieltests ausschließlich durch Entwickler. Pro Version Glassy und Classic jeweils ohne SkyGlass, mit Legacy und mit Split prüfen. Die PR-Vorlage hält offene Prüfungen sichtbar. Für die Abnahme beide Versionen zwischen den Entwicklern tauschen.

## Release und Fehlerfall

Eine Person übernimmt pro Version den Release. Erst auf „Release“ nach [AGENTS.md](../AGENTS.md) versionieren, testen und den annotierten Tag auf dem geprüften main-Commit veröffentlichen. Der [Workflow](../.github/workflows/release.yml) erzeugt beide Downloads und SHA256SUMS. Bei Ausfall zuerst Actions und vorhandene Assets prüfen. Einen unveränderten fehlgeschlagenen Lauf nur bei fehlendem Release erneut starten. Für eine Codekorrektur neuen Patchstand verwenden. Für einen Rückweg den letzten funktionierenden Download verwenden und eine Rücknahme per Revert-PR prüfen. Keine Tags verschieben.
