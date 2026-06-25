# Wyjaśnienie Kodu: Main.java 🚀

Klasa `Main` jest punktem wejścia do aplikacji. Odpowiada za kompozycję całego systemu (wstrzykiwanie zależności), autodetekcję środowiska oraz przekazanie sterowania do biblioteki Picocli.

---

## 📄 Kod źródłowy (`Main.java`)

```java
package com.youtube.downloader;

import com.youtube.downloader.application.usecase.DownloadVideoUseCase;
import com.youtube.downloader.infrastructure.adapter.YtDlpAdapter;
import com.youtube.downloader.presentation.cli.ConsoleUI;
import com.youtube.downloader.presentation.cli.DownloadCommand;
import picocli.CommandLine;

/**
 * Main entry point for the YouTube Video Downloader CLI.
 * Wires together all layers following Hexagonal Architecture.
 */
public final class Main {

    public static void main(String[] args) {
        // Infrastructure Layer - Adapter
        String ytDlpPath = detectYtDlpExecutable();
        YtDlpAdapter videoDownloader = new YtDlpAdapter(ytDlpPath);

        // Application Layer - Use Case
        DownloadVideoUseCase downloadVideoUseCase = new DownloadVideoUseCase(videoDownloader);

        // Presentation Layer - CLI
        ConsoleUI consoleUI = new ConsoleUI();
        DownloadCommand downloadCommand = new DownloadCommand(downloadVideoUseCase, consoleUI);

        // Execute
        CommandLine commandLine = new CommandLine(downloadCommand);
        int exitCode = commandLine.execute(args);
        System.exit(exitCode);
    }

    private static String detectYtDlpExecutable() {
        String customPath = System.getenv("YTDLP_PATH");
        if (customPath != null && !customPath.isBlank()) {
            return customPath;
        }

        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return isExecutableAvailable("yt-dlp.exe") ? "yt-dlp.exe" : "yt-dlp";
        }

        return "yt-dlp";
    }

    private static boolean isExecutableAvailable(String executable) {
        try {
            ProcessBuilder pb = new ProcessBuilder(executable, "--version");
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 1:** Definicja pakietu bazowego `com.youtube.downloader`.
*   **Linie 3-7:** Importy klas z poszczególnych warstw (prezentacji, infrastruktury, aplikacji) oraz klasy `CommandLine` z biblioteki `picocli`. Nasza klasa `Main` jako jedyna ma prawo importować klasy ze wszystkich warstw, ponieważ odpowiada za ich powiązanie.
*   **Linia 13:** Deklaracja klasy `Main` jako `final`. Klasa ta nie jest przeznaczona do dziedziczenia i nie posiada stanu wewnętrznego.
*   **Linia 15:** Metoda `public static void main` – standardowy punkt startowy aplikacji Java uruchamiany przez maszynę wirtualną.
*   **Linie 17-18 (Konstrukcja Adaptera):** Wywoływana jest metoda wykrywająca ścieżkę do `yt-dlp`, a następnie tworzona jest instancja [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] z warstwy infrastruktury. Przekazujemy ścieżkę do pliku wykonywalnego przez konstruktor.
*   **Linia 21 (Konstrukcja Use Case):** Tworzona jest instancja [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]] z warstwy aplikacji. Wstrzykujemy do niej utworzony adapter `videoDownloader` (który implementuje interfejs portu). Spełniona jest zasada Dependency Inversion – use case oczekuje interfejsu portu, a my przekazujemy mu konkretną implementację adaptera.
*   **Linie 24-25 (Konstrukcja CLI):** Tworzymy komponent wizualny [[02_Source_Explanation/presentation/cli/ConsoleUI|ConsoleUI]] oraz komendę konsolową [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]]. Do komendy CLI wstrzykujemy zależności: nasz Use Case do obsługi logiki oraz `ConsoleUI` do rysowania wyników na ekranie.
*   **Linie 28-30 (Uruchomienie Picocli):** Tworzona jest instancja parsera Picocli na bazie zdefiniowanej komendy. Metoda `execute(args)` analizuje surowe napisy przekazane przez użytkownika, mapuje je na pola adnotowane w klasie `DownloadCommand` i uruchamia metodę `call()`. Wynikowy kod wyjścia (`exitCode`) jest przekazywany do `System.exit()`, informując powłokę systemową o sukcesie (kod 0) lub błędzie (kod > 0).
*   **Linie 33-45 (`detectYtDlpExecutable`):** Metoda pomocnicza wykrywająca środowisko:
    *   Najpierw próbuje odczytać zmienną środowiskową `YTDLP_PATH` przy użyciu `System.getenv(...)`. Jeśli użytkownik ją zdefiniował, system pomija dalsze poszukiwania i ufa tej ścieżce.
    *   Następnie odpytuje właściwości systemowe o nazwę OS. Jeśli system zawiera ciąg `win` (Windows), uruchamia walidację dostępności pliku `yt-dlp.exe`. Jeśli plik z rozszerzeniem `.exe` odpowiada prawidłowo, używa tej nazwy, w przeciwnym wypadku cofa się do domyślnej nazwy `yt-dlp`.
    *   Dla systemów Linux i macOS domyślnie zwraca `yt-dlp`.
*   **Linie 47-56 (`isExecutableAvailable`):** Szybki test dostępności programu w systemie operacyjnym. Tworzy krótki proces wywołujący flagę `yt-dlp --version`. Zwrócenie kodu exit `0` oznacza, że program jest zainstalowany i gotowy do użycia. Przechwycenie jakiegokolwiek wyjątku (np. `IOException` w przypadku braku pliku w zmiennej PATH) zwraca wartość `false`.
