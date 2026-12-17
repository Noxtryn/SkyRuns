# Skyruns auf einem zweiten Rechner

## Einmalige Einrichtung

1. Die GitHub-Einladung für **Noxtryn/SkyRuns** mit dem eigenen Konto annehmen. Schreibzugriff genügt für normale Pushes. Branch- und Tag-Regeln gelten weiterhin.
2. Git, JDK 25, Python 3 und optional die GitHub CLI installieren. JAVA_HOME muss auf das JDK zeigen. Der Gradle Wrapper ist im Repo enthalten. Beim ersten Build werden Bibliotheken heruntergeladen.
3. Im Terminal mit `gh auth login` per Browser anmelden und `gh auth setup-git` für Git über HTTPS ausführen. Alternativ einen bereits eingerichteten Git-Zugang nutzen. Bei einem KI-Connector das eigene GitHub-Konto verbinden und nur SkyRuns auswählen. Die Anmeldung am anderen Rechner wird dadurch nicht geteilt.
4. Bei einer neuen Installation `git clone https://github.com/Noxtryn/SkyRuns.git` und `cd SkyRuns` ausführen. Eine vorhandene Arbeitskopie über die Regeln in [AGENTS.md](../AGENTS.md) aktualisieren. Nicht über lokale Arbeit klonen.
5. Mit `git remote -v`, `git status -sb`, `git config user.name`, `git config user.email` und `gh repo view Noxtryn/SkyRuns --json viewerPermission` prüfen, welches Projekt, welche Commit-Identität und welcher Zugriff aktiv sind.

Diese Befehle bauen und prüfen die Mod ohne Spielstart. Minecraft wird ausschließlich von den Entwicklern selbst gestartet.

## Windows mit PowerShell

```powershell
java -version
.\gradlew.bat --version
.\gradlew.bat build "-Pmc=26.2"
.\gradlew.bat build "-Pmc=26.3"
py -3 tools/check_package.py
py -3 -m unittest discover -s server
```

## Linux oder macOS

```bash
java -version
./gradlew --version
./gradlew build -Pmc=26.2
./gradlew build -Pmc=26.3
python3 tools/check_package.py
python3 -m unittest discover -s server
```

Die fertigen Dateien liegen in `build/26.2/libs` und `build/26.3/libs`. Für ein echtes Spielprofil die [Installationshinweise](../README.md) verwenden. Der Entwicklungsclient ersetzt keine Minecraft-Anmeldung. Die optionale Python-Anwendung unter server ist ein lokaler Testdienst für den Onlinezähler. Ein KI-Backend ist nicht enthalten.

## Gemeinsam arbeiten

Beide Rechner synchronisieren beim Start einer Aufgabe und vor dem Push. Ein laufender Editor wird dabei nicht automatisch überschrieben. Nach einem Rechnerwechsel zuerst die fertige Arbeit auf Rechner A pushen und danach auf Rechner B aktualisieren. Für parallele Arbeit getrennte Branches nutzen. Ein lokaler Commit ist auf dem zweiten Rechner erst nach dem Push erreichbar.

| Auftrag an die KI | Ergebnis |
| --- | --- |
| „Aktualisiere von GitHub“ | Remote prüfen, lokale Arbeit erhalten, sicheren Fast-Forward durchführen |
| „Implementiere …“ | Änderungen und Tests lokal durchführen |
| „Push“ | Synchronisieren, testen, committen und auf GitHub prüfen |
| „Release 0.4.1“ | Beispiel für eine neue Zielversion. Nach erfolgreicher Prüfung den passenden Tag pushen und den gemeinsamen Release überwachen |

Der [Release-Workflow](../.github/workflows/release.yml) wird nur durch einen neuen Versions-Tag ausgelöst. GitHub Actions muss für das Repo erlaubt sein. Bei fehlgeschlagenem Lauf zuerst prüfen, ob schon ein Release existiert. Vorhandene Tags nie verschieben. Ein normaler Push startet ausschließlich die Build-Prüfung.

[Gemeinsamer Ablauf mit Aufgabenverteilung und Übergabe](TEAM.md)
