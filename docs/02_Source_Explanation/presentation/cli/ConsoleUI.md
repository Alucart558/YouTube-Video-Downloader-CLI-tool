# Wyjaśnienie Kodu: presentation/cli/ConsoleUI.java 📺

Klasa `ConsoleUI` jest odpowiedzialna za całą interakcję wizualną z użytkownikiem w konsoli. Odpowiada za rysowanie dynamicznego paska postępu, obsługę kolorów ANSI oraz poprawne rozdzielanie komunikatów na strumień standardowy (`System.out`) i strumień błędów (`System.err`).

---

## 📄 Kod źródłowy (`ConsoleUI.java`)

```java
package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.io.PrintWriter;

/**
 * Console UI component for displaying download progress and messages.
 * Handles all user-facing output in the CLI.
 */
public final class ConsoleUI {

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";

    private final PrintWriter out;
    private final PrintWriter err;
    private final boolean colorEnabled;

    public ConsoleUI(PrintWriter out, PrintWriter err, boolean colorEnabled) {
        this.out = out;
        this.err = err;
        this.colorEnabled = colorEnabled;
    }

    public ConsoleUI() {
        this(new PrintWriter(System.out, true), new PrintWriter(System.err, true), true);
    }

    public void displayStart(String url, String outputPath, AudioFormat audioFormat) {
        String mode = audioFormat == null ? "video" : "audio (" + audioFormat.extension() + ")";
        println(ANSI_BLUE, "Starting download...");
        println(ANSI_BLUE, "  URL: " + url);
        println(ANSI_BLUE, "  Output: " + outputPath);
        println(ANSI_BLUE, "  Mode: " + mode);
        out.println();
        out.flush();
    }

    public void displayStatus(DownloadStatus status) {
        switch (status.state()) {
            case STARTED -> println(ANSI_YELLOW, "[STARTED] " + status.message().orElse("Initializing..."));
            case IN_PROGRESS -> {
                String progressBar = buildProgressBar(status.progressPercentage());
                String message = status.message().orElse("");
                out.print("\r" + progressBar + " " + String.format("%.1f%%", status.progressPercentage()) + " - " + message);
                out.flush();
            }
            case COMPLETED -> {
                out.println();
                println(ANSI_GREEN, "[COMPLETED] " + status.message().orElse("Download finished"));
            }
            case FAILED -> {
                out.println();
                String errorMsg = status.error()
                        .map(Throwable::getMessage)
                        .or(status::message)
                        .orElse("Unknown error");
                println(ANSI_RED, "[FAILED] " + errorMsg);
            }
        }
    }

    public void displaySuccess() {
        out.println();
        println(ANSI_GREEN, "✓ Download completed successfully!");
        out.flush();
    }

    public void displayError(String message) {
        println(err, ANSI_RED, "✗ Error: " + message);
        err.flush();
    }

    private String buildProgressBar(double progress) {
        int totalBars = 30;
        int filledBars = (int) (progress / 100.0 * totalBars);
        StringBuilder bar = new StringBuilder("[");

        for (int i = 0; i < totalBars; i++) {
            if (i < filledBars) {
                bar.append("=");
            } else if (i == filledBars) {
                bar.append(">");
            } else {
                bar.append(" ");
            }
        }

        bar.append("]");
        return bar.toString();
    }

    private void println(String color, String message) {
        println(out, color, message);
    }

    private void println(PrintWriter writer, String color, String message) {
        if (colorEnabled) {
            writer.println(color + message + ANSI_RESET);
        } else {
            writer.println(message);
        }
    }
}
```

---

## 🔍 Wyjaśnienie kluczowych elementów kodu

### 1. Kolory ANSI (Linie 14-18)
Definicja kodów sterujących standardu ANSI pozwalających na kolorowanie tekstu w terminalach (Unix Bash/Zsh oraz nowoczesnych terminalach Windows). 
*   `\u001B[32m` (Zielony) oznacza sukces,
*   `\u001B[31m` (Czerwony) oznacza błędy,
*   `\u001B[33m` (Żółty) oznacza stany przejściowe,
*   `\u001B[34m` (Niebieski) służy do wyświetlania nagłówków informacyjnych,
*   `\u001B[0m` (Reset) przywraca domyślny kolor tekstu w terminalu.

### 2. Konstruktory i elastyczność testowa (Linie 24-32)
*   Dwuargumentowy konstruktor przyjmuje obiekty `PrintWriter` dla wyjścia standardowego i błędów oraz flagę określającą, czy kolory ANSI są dozwolone. Pozwala to w testach jednostkowych (JUnit) wstrzyknąć sztuczne strumienie tekstowe i weryfikować poprawność wypisywanych znaków (jak w `ConsoleUITest`).
*   Konstruktor bezargumentowy wiąże wyjścia z konsolą systemową `System.out` oraz `System.err`.

### 3. Maszyna renderująca w `displayStatus` (Linie 44-66)
Mapuje stany obiektu `DownloadStatus` na odpowiednie zachowanie w konsoli:
*   `STARTED`: Wypisuje żółty komunikat o rozpoczęciu.
*   `IN_PROGRESS`: Najważniejszy element dynamiczny. Zaczyna się od znaku powrotu karetki **`\r`**. Sprawia on, że kursor w terminalu wraca na początek linii, a nowy pasek postępu nadpisuje stary tekst. Dzięki temu terminal nie zapełnia się tysiącem nowych linii, a pasek postępu wydaje się animowany.
*   `COMPLETED` i `FAILED`: Wypisują finalny komunikat i przenoszą kursor do nowej linii (`out.println()`), aby kolejny monit systemowy nie nadpisał paska postępu.

### 4. Algorytm paska postępu w `buildProgressBar` (Linie 79-96)
Buduje pasek postępu o stałej szerokości 30 znaków:
*   Oblicza, ile znaków równości (`=`) odpowiada aktualnemu procentowi (np. dla 50% będzie to 15 znaków).
*   Dodaje znak kierunku `>` na końcu wypełnienia jako wskaźnik ruchu.
*   Uzupełnia pozostałą przestrzeń spacjami i zamyka w nawiasach kwadratowych `[...]`.
*   Przykład wyjściowy dla 50%: `[===============>              ]`

### 5. Formatowanie liczb (Linia 50)
Format `%1f%%` zapewnia, że procenty są zawsze formatowane z dokładnie jednym miejscem po przecinku (np. `45.3%`), co zapobiega rozjeżdżaniu się szerokości paska postępu w terminalu z powodu długich ułamków okresowych.
