# Strategia Testowania 🧪

Jakość i stabilność projektu **YouTube Video Downloader CLI** jest gwarantowana przez rozbudowaną piramidę testów. Zgodnie z zasadami TDD (Test-Driven Development), testy były pisane równolegle z funkcjonalnościami, co zapobiegło błędom regresji.

---

## 📐 Podział Testów (Piramida Testowa)

Projekt zawiera trzy poziomy testów, zorganizowane w zależności od warstwy architektury heksagonalnej:

```mermaid
quadrantChart
    title Podział Testów w Projekcie
    x-axis Niski poziom izolacji --> Wysoki poziom izolacji
    y-axis Szybkie wykonanie --> Wolniejsze wykonanie
    "Testy Domeny: VideoUrlTest, DownloadStatusTest": [0.85, 0.85]
    "Testy Aplikacji (Mocks): DownloadVideoUseCaseTest": [0.75, 0.65]
    "Testy Integracyjne: ProgressParserTest": [0.55, 0.55]
    "Testy CLI: ConsoleUITest, DownloadCommandTest": [0.35, 0.35]
```

### 1. Testy Jednostkowe Domeny (Domain Unit Tests)
*   **Cel:** Weryfikacja czystej logiki biznesowej, niezmienności (immutability) i walidacji wejściowych.
*   **Brak zależności:** Te testy nie używają Mockito ani żadnych zewnętrznych mechanizmów systemu operacyjnego. Są niesamowicie szybkie (wykonują się w ułamku milisekundy).
*   **Klasy:** `VideoUrlTest`, `DownloadStatusTest`.

### 2. Testy Behawioralne Aplikacji (Application Usecase Tests)
*   **Cel:** Sprawdzenie przepływu biznesowego koordynowanego przez Use Case.
*   **Użycie Mocków:** Testy te sprawdzają interakcję z portem `VideoDownloaderPort`. Używają biblioteki Mockito do symulacji zachowania adaptera. Weryfikują m.in. czy poprawnie rzucany jest wyjątek domenowy `DownloadException` w przypadku problemów z zapisem w katalogu.
*   **Klasa:** `DownloadVideoUseCaseTest`.

### 3. Testy Integracyjne Infrastruktury (Infrastructure Integration Tests)
*   **Cel:** Testowanie parsowania tekstu oraz konfiguracji adapterów zewnętrznych.
*   **Unikanie pobierania plików:** Zamiast uruchamiać fizyczne ściąganie z sieci (co uczyniłoby testy powolnymi i niestabilnymi), testy integracyjne sprawdzają parser wyrażeń regularnych (`ProgressParserTest`) na rzeczywistych liniach logów pobranych z dokumentacji `yt-dlp`.
*   **Klasy:** `ProgressParserTest`, `YtDlpAdapterTest`.

### 4. Testy Prezentacji (Presentation / CLI Tests)
*   **Cel:** Weryfikacja poprawności formatowania tekstu w konsoli oraz mapowania argumentów linii poleceń.
*   **Klasy:** `ConsoleUITest`, `DownloadCommandTest`.

---

## ⚠️ Wyzwanie: Uruchamianie testów pod Javą 25

W środowiskach developerskich korzystających z nowej wersji **Java 25** (obecnie w fazie aktywnego rozwoju), faza testowa Maven kończy się błędem.

### 🔍 Przyczyna Techniczna:
*   Biblioteka Mockito wykorzystuje ByteBuddy do tworzenia mocków (dynamicznych klas potomnych).
*   Format plików klas Java 25 (Class Version 69) nie jest rozpoznawany przez ByteBuddy w wersji 1.15.11, co skutkuje błędem `java.lang.IllegalStateException: Java 25 (69) is not supported...`.

### 🛠️ Rozwiązania i Obejścia dla Deweloperów:

| Środowisko / Sytuacja | Rozwiązanie | Polecenie / Działanie |
| :--- | :--- | :--- |
| **Lokalne (Standardowe)** | Przełącz się na stabilną wersję **Java 21 (LTS)** | Ustaw `JAVA_HOME` na JDK 21. Wszystkie 51 testów przejdzie wtedy pomyślnie. |
| **Java 25 (Szybka kompilacja)** | Pomiń testy CLI opierające się na mockowaniu | `mvn test -Dtest=!DownloadCommandTest` |
| **Budowanie produkcyjne** | Wygenerowanie fat-JAR bez testów | `mvn clean package -DskipTests` (Uwaga: CLI na JDK 25 działa w 100% sprawnie, problem dotyczy tylko Mockito w testach). |
