# Wyjaśnienie Kodu: application/usecase/DownloadVideoUseCase.java ⚙️

Klasa `DownloadVideoUseCase` to reprezentacja przypadku użycia (Use Case) w warstwie aplikacji. Jej jedynym zadaniem (Single Responsibility) jest koordynacja procesu pobierania poprzez walidację wymagań biznesowych oraz oddelegowanie zadania do portu.

---

## 📄 Kod źródłowy (`DownloadVideoUseCase.java`)

```java
package com.youtube.downloader.application.usecase;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.port.VideoDownloaderPort;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Use case for downloading videos.
 * This orchestrates the download process by delegating to the VideoDownloaderPort.
 * Follows the Single Responsibility Principle - only coordinates the download flow.
 */
public class DownloadVideoUseCase {
    private final VideoDownloaderPort videoDownloader;

    public DownloadVideoUseCase(VideoDownloaderPort videoDownloader) {
        this.videoDownloader = Objects.requireNonNull(videoDownloader, "VideoDownloaderPort cannot be null");
    }

    /**
     * Executes the download operation.
     *
     * @param request the download request
     * @param statusCallback callback to receive status updates during download
     * @throws DownloadException if the download fails
     * @throws IllegalArgumentException if request is null
     */
    public void execute(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException {
        Objects.requireNonNull(request, "Download request cannot be null");
        Objects.requireNonNull(statusCallback, "Status callback cannot be null");

        validateRequest(request);
        videoDownloader.download(request, statusCallback);
    }

    private void validateRequest(DownloadRequest request) throws DownloadException {
        if (!request.outputDirectory().toFile().exists()) {
            throw new DownloadException("Output directory does not exist: " + request.outputDirectory());
        }

        if (!request.outputDirectory().toFile().isDirectory()) {
            throw new DownloadException("Output path is not a directory: " + request.outputDirectory());
        }

        if (!request.outputDirectory().toFile().canWrite()) {
            throw new DownloadException("Output directory is not writable: " + request.outputDirectory());
        }
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 16:** Deklaracja klasy `DownloadVideoUseCase`. Nie jest ona oznaczona jako `final` (co pozwala na łatwe tworzenie mocków w niektórych starszych konfiguracjach testowych).
*   **Linia 17:** Prywatne, finalne pole `videoDownloader` typu [[02_Source_Explanation/application/port/VideoDownloaderPort|VideoDownloaderPort]]. Klasa korzysta z interfejsu (abstrakcji), a nie z konkretnej klasy adaptera, co jest kluczowe dla zachowania niezależności warstw.
*   **Linia 19 (Konstruktor):** Inicjalizuje port wyjściowy. Użycie `Objects.requireNonNull` zabezpiecza system przed próbą wstrzyknięcia referencji typu `null`, co natychmiast zgłosi `NullPointerException`.
*   **Linie 31-37 (`execute`):** Główny punkt wykonawczy przypadku użycia:
    *   **Linie 32-33:** Weryfikacja, czy parametry wejściowe (żądanie oraz callback) nie są nullami.
    *   **Linia 35:** Wywołanie prywatnej metody walidującej `validateRequest(request)`.
    *   **Linia 36:** Przekazanie żądania i callbacku bezpośrednio do zaimplementowanego adaptera portu `videoDownloader`.
*   **Linie 39-51 (`validateRequest`):** Logika weryfikacji katalogu wyjściowego na dysku fizycznym. Chroni aplikację przed uruchomieniem powolnego procesu `yt-dlp` w sytuacji, gdy zapis i tak byłby niemożliwy:
    *   **Linie 40-42:** Sprawdzenie, czy wskazany folder fizycznie istnieje na dysku. Jeśli nie, rzucany jest `DownloadException`.
    *   **Linie 44-46:** Sprawdzenie, czy podana ścieżka rzeczywiście jest katalogiem (a nie np. zwykłym plikiem tekstowym). Jeśli nie, rzucany jest `DownloadException`.
    *   **Linie 48-50:** Sprawdzenie uprawnień zapisu (`canWrite()`) dla bieżącego użytkownika uruchamiającego aplikację w danym folderze. W przypadku braku uprawnień rzucany jest `DownloadException`.
