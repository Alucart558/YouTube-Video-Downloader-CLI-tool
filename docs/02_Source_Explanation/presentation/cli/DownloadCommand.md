# Wyjaśnienie Kodu: presentation/cli/DownloadCommand.java ⌨️

Klasa `DownloadCommand` to adapter warstwy prezentacji (Presentation Layer Adapter). Odpowiada za mapowanie argumentów linii poleceń na obiekty domeny oraz uruchamianie przypadku użycia. Wykorzystuje bibliotekę **Picocli** do deklaratywnej definicji parametrów CLI.

---

## 📄 Kod źródłowy (`DownloadCommand.java`)

```java
package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.usecase.DownloadVideoUseCase;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.VideoUrl;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * Picocli command for downloading YouTube videos.
 * Follows Hexagonal Architecture - this is the presentation layer adapter.
 */
@Command(
        name = "download",
        description = "Download a YouTube video or extract audio",
        mixinStandardHelpOptions = true,
        version = "1.0.0"
)
public final class DownloadCommand implements Callable<Integer> {

    @Parameters(
            index = "0",
            description = "YouTube video URL to download",
            paramLabel = "URL"
    )
    private String url;

    @Option(
            names = {"-o", "--output"},
            description = "Output directory (default: current directory)",
            defaultValue = "."
    )
    private String outputDirectory;

    @Option(
            names = {"-a", "--audio"},
            description = "Extract audio only. Valid formats: ${COMPLETION-CANDIDATES}",
            paramLabel = "FORMAT"
    )
    private AudioFormat audioFormat;

    private final DownloadVideoUseCase downloadVideoUseCase;
    private final ConsoleUI consoleUI;

    public DownloadCommand(DownloadVideoUseCase downloadVideoUseCase, ConsoleUI consoleUI) {
        this.downloadVideoUseCase = Objects.requireNonNull(downloadVideoUseCase, "Use case cannot be null");
        this.consoleUI = Objects.requireNonNull(consoleUI, "Console UI cannot be null");
    }

    @Override
    public Integer call() {
        try {
            VideoUrl videoUrl = VideoUrl.of(url);
            Path outputPath = Paths.get(outputDirectory).toAbsolutePath().normalize();

            DownloadRequest request = audioFormat == null
                    ? DownloadRequest.videoDownload(videoUrl, outputPath)
                    : DownloadRequest.audioDownload(videoUrl, outputPath, audioFormat);

            consoleUI.displayStart(videoUrl.value(), outputPath.toString(), audioFormat);

            downloadVideoUseCase.execute(request, status -> consoleUI.displayStatus(status));

            consoleUI.displaySuccess();
            return 0;

        } catch (IllegalArgumentException e) {
            consoleUI.displayError("Invalid input: " + e.getMessage());
            return 1;
        } catch (DownloadException e) {
            consoleUI.displayError("Download failed: " + e.getMessage());
            return 1;
        } catch (Exception e) {
            consoleUI.displayError("Unexpected error: " + e.getMessage());
            return 2;
        }
    }
}
```

---

## 🔍 Wyjaśnienie kluczowych elementów kodu

### 1. Adnotacje Picocli (Linie 21-48)
*   `@Command`: Definiuje metadane narzędzia. Opcja `mixinStandardHelpOptions = true` automatycznie dodaje wsparcie dla flag pomocy (`-h, --help`) oraz wersji (`-V, --version`).
*   `@Parameters(index = "0")`: Określa parametr pozycyjny. Oznacza to, że adres URL musi być pierwszym argumentem bez żadnej flagi przed nim.
*   `@Option(names = {"-o", "--output"})`: Opcjonalna flaga wskazująca folder zapisu. Posiada domyślną wartość `defaultValue = "."`, wskazującą na bieżący folder roboczy.
*   `@Option(names = {"-a", "--audio"})`: Flaga określająca format wyodrębniania audio. Zwróć uwagę, że pole jest typu [[02_Source_Explanation/domain/model/AudioFormat|AudioFormat]] (enum). Picocli automatycznie sparsuje wpisany przez użytkownika tekst (np. `mp3`) na wartość enuma. Znacznik `${COMPLETION-CANDIDATES}` w opisie wygeneruje na ekranie pomocy listę dozwolonych opcji na podstawie wartości tego enuma.

### 2. Konstruktor (Linie 53-56)
Klasyczny przykład Dependency Injection. Wstrzykujemy tutaj [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]] oraz [[02_Source_Explanation/presentation/cli/ConsoleUI|ConsoleUI]]. Chroni to naszą komendę przed koniecznością samodzielnego tworzenia i konfigurowania logiki biznesowej czy wyjścia konsoli.

### 3. Kontrola wykonania w `call` (Linie 58-85)
Klasa implementuje interfejs `Callable<Integer>`. Zwracany typ `Integer` reprezentuje kod wyjścia (exit code) aplikacji przekazywany do systemu operacyjnego.
*   **Linia 61:** Mapowanie surowego Stringa na bezpieczny typ domenowy `VideoUrl`. W tym miejscu może zostać rzucony wyjątek `IllegalArgumentException`, jeśli adres jest nieprawidłowy.
*   **Linia 62:** Konwersja ścieżki wejściowej na absolutną i jej normalizacja (usunięcie zbędnych znaków relatywnych typu `.` i `..`), aby uniknąć problemów w adapterach zewnętrznych.
*   **Linie 64-66:** W zależności od tego, czy użytkownik użył flagi `-a`, tworzone jest żądanie pobrania samego wideo lub wyodrębnienia dźwięku.
*   **Linia 70 (Uruchomienie Use Case):** Wywołanie logiki biznesowej. Jako callback przekazujemy lambdę: `status -> consoleUI.displayStatus(status)`. Za każdym razem, gdy adapter wyśle nową informację o postępie, trafi ona bezpośrednio do UI konsoli bez blokowania wątku głównego.

### 4. Kody wyjścia i obsługa błędów (Linie 75-84)
Zastosowano precyzyjne mapowanie błędów na standardowe kody wyjścia systemów operacyjnych:
*   `IllegalArgumentException` (błędy walidacji URL/parametrów) -> Wyświetlenie czerwonego błędu i zwrot kodu `1` (błąd użytkownika).
*   `DownloadException` (błędy pobierania, brak pliku yt-dlp, brak uprawnień zapisu) -> Wyświetlenie czerwonego błędu i zwrot kodu `1` (błąd wykonania).
*   `Exception` (nieprzewidziane błędy systemowe, np. OutOfMemory) -> Wyświetlenie czerwonego błędu i zwrot kodu `2` (błąd krytyczny).
*   Pomyślne zakończenie zwraca kod `0` (sukces).
