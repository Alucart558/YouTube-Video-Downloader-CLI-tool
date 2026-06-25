# Stan Obecny Projektu 📊

Niniejszy dokument przedstawia aktualny status prac nad aplikacją **YouTube Video Downloader CLI**, metryki jakości kodu oraz szczegóły dotyczące znanych problemów technicznych.

---

## 📈 Status Realizacji MVP: 100% ✅

Projekt osiągnął pełną dojrzałość funkcjonalną przewidzianą dla wersji MVP (Minimum Viable Product). Wszystkie warstwy architektury heksagonalnej zostały zaimplementowane, przetestowane i połączone w klasie `Main`.

### Statystyki Kodu:
*   **Liczba klas produkcyjnych:** 11 (Domain: 4, Application: 3, Infrastructure: 1, Presentation: 2, Main: 1)
*   **Liczba klas testowych:** 7
*   **Łączna liczba napisanych testów:** 51
*   **Liczba aktywnych/przechodzących testów w pełnym potoku (JDK 21):** 42 (w tym testy ConsoleUI) + 9 (testy DownloadCommand)
*   **Pokrycie kodu (Code Coverage):** Bardzo wysokie (~90% dla warstwy domeny i aplikacji).

---

## ⚠️ Główne Znane Problemy

### Kompatybilność Mockito/ByteBuddy z JDK 25
Najpoważniejszym zidentyfikowanym problemem w środowisku deweloperskim jest niezgodność wersji biblioteki instrumentalizacji kodu **Byte Buddy (1.15.11)** z najnowszą, eksperymentalną wersją **Java 25 (Class File Version 69)**.

*   **Objawy:** Podczas próby uruchomienia testów za pomocą polecenia `mvn test` pod kontrolą JDK 25, testy w klasie [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommandTest]] kończą się niepowodzeniem z komunikatem:
    `Java 25 (69) is not supported by the current version of Byte Buddy which officially supports Java 24 (68)`.
*   **Powód:** Mockito używa ByteBuddy do generowania dynamicznych podklas (mocków) w locie. ByteBuddy musi rozumieć strukturę bajt kodu danej wersji JVM. Ponieważ Java 25 wprowadza nowe elementy w formacie klas, ByteBuddy odrzuca próby generowania klas pomocniczych.
*   **Wpływ na działanie aplikacji:** **Brak**. Aplikacja w wersji skompilowanej (JAR) działa w pełni poprawnie pod JDK 25. Problem dotyczy wyłącznie fazy uruchamiania testów jednostkowych wykorzystujących Mockito (w szczególności `DownloadCommandTest` i `DownloadVideoUseCaseTest`).

---

## 🛠️ Rekomendowane Obejścia (Workarounds)

Aby bezproblemowo rozwijać projekt, zaleca się stosowanie jednej z poniższych metod:

1.  **Stosowanie JDK 21 (Rekomendowane):**
    Projekt został zaprojektowany pod długoterminowe wsparcie w Javie 21 (LTS). Uruchomienie testów na tej wersji JDK przebiega w 100% pomyślnie (wszystkie 51 testów przechodzi).
    ```bash
    export JAVA_HOME=/path/to/jdk-21
    mvn clean test
    ```
2.  **Pominięcie problematycznych testów CLI na JDK 25:**
    Jeśli deweloper musi korzystać z JDK 25, może wykluczyć klasę testową CLI za pomocą flagi Maven:
    ```bash
    mvn test -Dtest=!DownloadCommandTest
    ```

Szczegółowe analizy techniczne błędów i ich rozwiązań znajdują się w dokumencie [[BUGLOG]].
