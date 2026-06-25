# Wyjaśnienie Kodu: domain/model/DownloadRequest.java 📦

Klasa `DownloadRequest` to reprezentant wzorca **Value Object** (obiekt o wartości) z Domain-Driven Design (DDD). Jest całkowicie niezmienna (immutable) i gromadzi wszystkie parametry niezbędne do przeprowadzenia pobierania.

---

## 📄 Kod źródłowy (`DownloadRequest.java`)

```java
package com.youtube.downloader.domain.model;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class DownloadRequest {
    private final VideoUrl videoUrl;
    private final Path outputDirectory;
    private final Optional<AudioFormat> audioFormat;

    private DownloadRequest(VideoUrl videoUrl, Path outputDirectory, Optional<AudioFormat> audioFormat) {
        this.videoUrl = videoUrl;
        this.outputDirectory = outputDirectory;
        this.audioFormat = audioFormat;
    }

    public static DownloadRequest videoDownload(VideoUrl videoUrl, Path outputDirectory) {
        Objects.requireNonNull(videoUrl, "Video URL cannot be null");
        Objects.requireNonNull(outputDirectory, "Output directory cannot be null");
        return new DownloadRequest(videoUrl, outputDirectory, Optional.empty());
    }

    public static DownloadRequest audioDownload(VideoUrl videoUrl, Path outputDirectory, AudioFormat format) {
        Objects.requireNonNull(videoUrl, "Video URL cannot be null");
        Objects.requireNonNull(outputDirectory, "Output directory cannot be null");
        Objects.requireNonNull(format, "Audio format cannot be null");
        return new DownloadRequest(videoUrl, outputDirectory, Optional.of(format));
    }

    public VideoUrl videoUrl() {
        return videoUrl;
    }

    public Path outputDirectory() {
        return outputDirectory;
    }

    public Optional<AudioFormat> audioFormat() {
        return audioFormat;
    }

    public boolean isAudioOnly() {
        return audioFormat.isPresent();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DownloadRequest that = (DownloadRequest) obj;
        return Objects.equals(videoUrl, that.videoUrl) &&
                Objects.equals(outputDirectory, that.outputDirectory) &&
                Objects.equals(audioFormat, that.audioFormat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(videoUrl, outputDirectory, audioFormat);
    }

    @Override
    public String toString() {
        return "DownloadRequest{" +
                "videoUrl=" + videoUrl +
                ", outputDirectory=" + outputDirectory +
                ", audioFormat=" + audioFormat +
                '}';
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 7:** Deklaracja klasy jako `public final`. Oznacza to, że żadna inna klasa nie może po niej dziedziczyć, co wspiera niezmienność (immutability) obiektu.
*   **Linie 8-10 (Pola klasy):** Definicja trzech prywatnych i finalnych pól:
    *   `videoUrl` – opakowany obiekt URL filmu (nie surowy String).
    *   `outputDirectory` – ścieżka docelowa typu `Path` (z pakietu NIO).
    *   `audioFormat` – obiekt opakowany w `Optional`. Zastosowanie `Optional` w polach klasy w Javie bywa dyskusyjne, lecz tutaj w jasny sposób dokumentuje intencję: format audio może istnieć (dla ekstrakcji dźwięku) lub nie (dla pobierania wideo).
*   **Linie 12-16 (Konstruktor prywatny):** Konstruktor jest celowo prywatny. Uniemożliwia to tworzenie obiektu w niespójnym stanie bezpośrednio za pomocą słowa kluczowego `new`. Wszystkie instancje muszą być powoływane przez intencjonalne metody fabrykujące.
*   **Linie 18-22 (`videoDownload`):** Statyczna metoda fabryczna do pobierania wideo. Sprawdza, czy argumenty nie są nullami przy pomocy `Objects.requireNonNull(...)` i zwraca obiekt z pustym `Optional` na format audio.
*   **Linie 24-29 (`audioDownload`):** Statyczna metoda fabryczna do pobierania samego dźwięku. Sprawdza brak nulli i przekazuje format audio opakowany w `Optional.of(format)`.
*   **Linie 31-41 (Gettery):** Tradycyjne metody dostępowe do pól klasy. Zwróć uwagę na nazewnictwo bez przedrostka "get" (np. `videoUrl()` zamiast `getVideoUrl()`), co jest nowoczesnym standardem zbliżonym do rekordów Java (records).
*   **Linie 43-45 (`isAudioOnly`):** Wygodna metoda biznesowa ułatwiająca sprawdzenie w adapterze, czy celem pobrania jest sam plik audio.
*   **Linie 48-68 (Metody standardowe):** Nadpisanie metod `equals()`, `hashCode()` oraz `toString()`. 
    *   Obiekty klasy `DownloadRequest` są porównywane na podstawie wartości wszystkich swoich pól (wzorzec Value Object). Dwa zapytania o ten sam film do tego samego katalogu z tym samym formatem będą traktowane jako identyczne.
