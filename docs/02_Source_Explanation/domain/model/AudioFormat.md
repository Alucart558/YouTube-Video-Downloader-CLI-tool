# Wyjaśnienie Kodu: domain/model/AudioFormat.java 🎵

Enum `AudioFormat` definiuje zbiór wspieranych przez aplikację formatów audio do wyodrębniania ścieżki dźwiękowej z wideo YouTube.

---

## 📄 Kod źródłowy (`AudioFormat.java`)

```java
package com.youtube.downloader.domain.model;

public enum AudioFormat {
    MP3("mp3"),
    M4A("m4a"),
    WAV("wav"),
    FLAC("flac");

    private final String extension;

    AudioFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }

    @Override
    public String toString() {
        return extension;
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 1:** Definicja pakietu domeny `com.youtube.downloader.domain.model`. Zgodnie z architekturą heksagonalną, pakiet ten nie ma prawa importować klas z innych warstw.
*   **Linia 3:** Deklaracja typu enum o nazwie `AudioFormat`. Użycie enuma zapewnia typowanie silne i ogranicza wybór formatów wyłącznie do dozwolonych opcji na poziomie kompilacji.
*   **Linie 4-7:** Definicje dostępnych wartości enum wraz z ich wewnętrznymi reprezentacjami tekstowymi (rozszerzeniami plików):
    *   `MP3` – najpopularniejszy format stratny,
    *   `M4A` – format stratny oparty na AAC,
    *   `WAV` – format bezstratny, nieskompresowany,
    *   `FLAC` – format bezstratny, skompresowany.
*   **Linia 9:** Deklaracja prywatnego pola finalnego `extension` typu `String` przechowującego tekstowe rozszerzenie pliku wymagane przez `yt-dlp` (np. `"mp3"`).
*   **Linie 11-13:** Konstruktor enuma. Jest on prywatny z natury. Przypisuje przekazaną wartość tekstową do pola `extension`.
*   **Linie 15-17:** Metoda `extension()` zwracająca wartość pola `extension`. Służy do pobierania rozszerzenia w adapterze pobierającym podczas budowania komendy.
*   **Linie 19-22:** Nadpisanie metody `toString()`, aby zwracała surowe rozszerzenie. Ułatwia to integrację z biblioteką Picocli – dzięki temu na ekranie pomocy opcje będą wyświetlane w czytelnej formie (jako `mp3, m4a, wav, flac`), a nie wielkimi literami.
