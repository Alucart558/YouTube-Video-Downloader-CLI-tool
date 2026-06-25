# Wyjaśnienie Kodu: infrastructure/adapter/YtDlpAdapter.java ⚙️

Klasa `YtDlpAdapter` to konkretny adapter infrastruktury (Infrastructure Adapter) implementujący interfejs [[02_Source_Explanation/application/port/VideoDownloaderPort|VideoDownloaderPort]]. Klasa ta integruje się bezpośrednio z systemem operacyjnym poprzez wywoływanie procesu `yt-dlp` za pomocą mechanizmu `ProcessBuilder` oraz asynchroniczny odczyt strumieni w celu uniknięcia deadlocków.

---

## 📄 Kod źródłowy (`YtDlpAdapter.java`)

```java
package com.youtube.downloader.infrastructure.adapter;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.port.VideoDownloaderPort;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adapter that implements VideoDownloaderPort using the yt-dlp executable.
 * Follows Hexagonal Architecture - this is the concrete implementation that depends on external tool.
 */
public final class YtDlpAdapter implements VideoDownloaderPort {

    private static final Pattern PROGRESS_PATTERN = Pattern.compile(
            "\\[download\\]\\s+(\\d+\\.\\d+)%"
    );

    private final String ytDlpExecutablePath;

    public YtDlpAdapter(String ytDlpExecutablePath) {
        if (ytDlpExecutablePath == null || ytDlpExecutablePath.isBlank()) {
            throw new IllegalArgumentException("yt-dlp executable path cannot be null or blank");
        }
        this.ytDlpExecutablePath = ytDlpExecutablePath;
    }

    /**
     * Convenience constructor that assumes yt-dlp is on system PATH
     */
    public YtDlpAdapter() {
        this("yt-dlp");
    }

    @Override
    public void download(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException {
        Objects.requireNonNull(request, "Download request cannot be null");
        Objects.requireNonNull(statusCallback, "Status callback cannot be null");

        statusCallback.accept(DownloadStatus.started("Initializing download..."));

        List<String> command = buildCommand(request);

        try {
            executeDownload(command, statusCallback);
        } catch (IOException e) {
            throw new DownloadException("Failed to execute yt-dlp: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DownloadException("Download was interrupted", e);
        }
    }

    private List<String> buildCommand(DownloadRequest request) {
        List<String> command = new ArrayList<>();
        command.add(ytDlpExecutablePath);

        // Output directory
        command.add("-o");
        command.add(request.outputDirectory().resolve("%(title)s.%(ext)s").toString());

        // Audio extraction if requested
        if (request.isAudioOnly()) {
            command.add("-x"); // Extract audio
            command.add("--audio-format");
            command.add(request.audioFormat().orElseThrow().extension());
        }

        // Progress updates
        command.add("--newline"); // Force newline after each output line
        command.add("--no-playlist"); // Download single video only

        // Video URL
        command.add(request.videoUrl().value());

        return command;
    }

    private void executeDownload(List<String> command, Consumer<DownloadStatus> statusCallback)
            throws IOException, InterruptedException, DownloadException {

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(false); // Keep stdout and stderr separate

        Process process = processBuilder.start();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        try {
            // Read stdout asynchronously for progress updates
            executorService.submit(() -> readOutputStream(process, statusCallback));

            // Read stderr asynchronously for error messages
            List<String> errorLines = new ArrayList<>();
            executorService.submit(() -> readErrorStream(process, errorLines));

            // Wait for process to complete
            int exitCode = process.waitFor();

            // Shutdown executor and wait for stream readers to finish
            executorService.shutdown();
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }

            if (exitCode == 0) {
                statusCallback.accept(DownloadStatus.completed("Download completed successfully"));
            } else {
                String errorMessage = errorLines.isEmpty()
                    ? "yt-dlp exited with code " + exitCode
                    : String.join("\n", errorLines);
                throw new DownloadException("Download failed: " + errorMessage);
            }

        } finally {
            if (!executorService.isShutdown()) {
                executorService.shutdownNow();
            }
            process.destroy();
        }
    }

    private void readOutputStream(Process process, Consumer<DownloadStatus> statusCallback) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                parseProgressLine(line, statusCallback);
            }

        } catch (IOException e) {
            // Stream closed or process terminated - this is expected
        }
    }

    private void readErrorStream(Process process, List<String> errorLines) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (errorLines) {
                    errorLines.add(line);
                }
            }

        } catch (IOException e) {
            // Stream closed or process terminated - this is expected
        }
    }

    private void parseProgressLine(String line, Consumer<DownloadStatus> statusCallback) {
        if (line == null || line.isBlank()) {
            return;
        }

        Matcher matcher = PROGRESS_PATTERN.matcher(line);
        if (matcher.find()) {
            try {
                double progress = Double.parseDouble(matcher.group(1));
                statusCallback.accept(DownloadStatus.inProgress(progress, line.trim()));
            } catch (NumberFormatException e) {
                // Ignore malformed progress values
            }
        } else if (line.contains("[download]") || line.contains("Downloading")) {
            // Generic download message without percentage
            statusCallback.accept(DownloadStatus.inProgress(0.0, line.trim()));
        }
    }
}
```

---

## 🔍 Wyjaśnienie kluczowych sekcji kodu

### 1. Ekstrakcja postępu i Regex (Linie 28-30)
Wzór wyrażenia regularnego `PROGRESS_PATTERN` to `\[download\]\s+(\d+\.\d+)%`. Służy do wyłapywania linii generowanych przez `yt-dlp` podczas ściągania, takich jak: `[download]  45.3% of 12.00MiB...`. Dopasowana grupa pierwsza to `45.3`, która jest zamieniana na liczbę zmiennoprzecinkową.

### 2. Konstruktory (Linie 34-46)
*   Pierwszy konstruktor przyjmuje ścieżkę do pliku wykonywalnego i waliduje jej obecność (nie może być null ani pusta).
*   Drugi (bezargumentowy) to konstruktor wygody, który zakłada, że program `yt-dlp` znajduje się w globalnej ścieżce systemowej (`PATH`).

### 3. Orkiestracja pobierania w `download` (Linie 48-65)
Zapisuje stan początkowy (STARTED), buduje listę argumentów polecenia (`buildCommand`) i uruchamia metodę `executeDownload`. Wszystkie błędy wejścia/wyjścia (`IOException`) oraz przerwania wątków (`InterruptedException`) są wyłapywane i pakowane w wyjątek domenowy `DownloadException`.

### 4. Budowanie polecenia w `buildCommand` (Linie 67-90)
Tworzy listę parametrów przekazywanych do `ProcessBuilder`. Zapewnia to poprawne mapowanie katalogu wyjściowego z szablonem nazwy pliku, formatu audio (jeśli zażądano) oraz dodaje flagę `--newline` ułatwiającą odczyt strumieni w czasie rzeczywistym.

### 5. Wykonanie i asynchroniczne czytanie w `executeDownload` (Linie 92-134)
*   **Linia 98:** Uruchomienie fizycznego procesu systemowego.
*   **Linia 100:** Utworzenie puli wątków `ExecutorService` o stałym rozmiarze 2.
*   **Linie 104-108:** Zlecenie asynchronicznego odczytu `stdout` (wątek 1) oraz `stderr` (wątek 2). Odczyt w osobnych wątkach chroni przed zablokowaniem buforów systemowych (Deadlock).
*   **Linia 111:** Metoda `process.waitFor()` blokuje wątek główny aplikacji do czasu zakończenia działania `yt-dlp`.
*   **Linie 114-117:** Zamknięcie puli wątków i oczekiwanie do 5 sekund na zakończenie czytania strumieni.
*   **Linie 119-126:** Jeśli kod wyjścia procesu to `0` (sukces), adapter wysyła status `COMPLETED`. W przeciwnym wypadku zbiera błędy zapisane asynchronicznie przez wątek drugi i rzuca `DownloadException` z pełnym opisem błędu.
*   **Linie 128-133 (Sekcja finally):** Gwarantuje zwolnienie zasobów: zamknięcie puli wątków (`shutdownNow()`) oraz zniszczenie procesu systemowego (`process.destroy()`), co zapobiega powstawaniu procesów-zombie.

### 6. Parsowanie linii w `parseProgressLine` (Linie 166-183)
Wyszukuje dopasowania w tekście wyjściowym procesu. Jeśli linia pasuje do wzorca procentowego, parsuje go i wysyła obiekt `DownloadStatus.inProgress(...)`. Jeśli nie ma procentów, ale linia zawiera słowa kluczowe `[download]` lub `Downloading` (np. informacja o miejscu docelowym zapisu), przekazuje ją do konsoli z postępem `0.0`, aby użytkownik widział logi diagnostyczne.
