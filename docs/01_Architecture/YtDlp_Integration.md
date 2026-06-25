# Integracja z yt-dlp 🛠️

Jednym z najważniejszych aspektów infrastrukturalnych projektu jest uruchamianie i kontrolowanie zewnętrznego programu narzędziowego **`yt-dlp`** z poziomu kodu Java. Integracja ta jest w całości hermetyzowana w klasie [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]].

---

## 🏗️ Użycie `ProcessBuilder`

Java dostarcza klasę `ProcessBuilder` do tworzenia i kontrolowania procesów systemu operacyjnego. W projekcie komenda budowana jest dynamicznie na podstawie parametrów żądania:

```java
ProcessBuilder processBuilder = new ProcessBuilder(command);
processBuilder.redirectErrorStream(false); // Zachowaj podział na stdout i stderr
Process process = processBuilder.start();
```

### Flagi przekazywane do `yt-dlp`:
*   `-o <template>` – definiuje ścieżkę zapisu pliku docelowego. Szablon `%(title)s.%(ext)s` sprawia, że plik będzie nazywał się tak samo jak wideo na YouTube.
*   `-x --audio-format <format>` – dodawane tylko w trybie pobierania dźwięku (np. `-x --audio-format mp3`).
*   `--newline` – kluczowa flaga zmuszająca `yt-dlp` do wysyłania znaku końca linii `\n` po każdej aktualizacji postępu (zamiast standardowego znaku powrotu karetki `\r`).
*   `--no-playlist` – upewnia się, że nawet jeśli URL wskazuje na listę odtwarzania, zostanie pobrany tylko wskazany pojedynczy film.

---

## 🧵 Mechanizm Asynchronicznego Odczytu Strumieni

Klasyczny proces w Javie posiada trzy strumienie komunikacji:
1.  `InputStream` (stdout) – dane wysyłane przez proces do konsoli.
2.  `ErrorStream` (stderr) – komunikaty o błędach wysyłane przez proces.
3.  `OutputStream` (stdin) – dane przesyłane z Javy do procesu (w naszym projekcie nieużywany).

Domyślnie system operacyjny posiada mały bufor na wyjście procesu. Jeśli `yt-dlp` wygeneruje dużo logów, a nasza aplikacja ich nie odbierze, bufor się przepełni i proces zostanie zablokowany (**Deadlock**). 

Aby temu zapobiec, zaimplementowano asynchroniczny odczyt za pomocą **`ExecutorService`** z pulą dwóch wątków roboczych:

```mermaid
sequenceDiagram
    participant Main as Wątek Główny (waitFor)
    participant Pool as ExecutorService (2 wątki)
    participant Proc as Proces yt-dlp
    
    Main->>Proc: Uruchomienie (processBuilder.start())
    Main->>Pool: Zlecenie odczytu (stdout & stderr)
    par Wątek 1 (Stdout Reader)
        Pool->>Proc: Odczytuje stdout linia po linii
        Note over Pool,Proc: Parsowanie postępu Regexem
    and Wątek 2 (Stderr Reader)
        Pool->>Proc: Odczytuje stderr linia po linii
        Note over Pool,Proc: Zapisywanie błędów do listy
    end
    Main->>Proc: waitFor() - oczekiwanie na kod wyjścia
    Proc-->>Main: Zakończenie procesu (exit code)
    Main->>Pool: Zamknięcie wątków (shutdown)
```

### Implementacja wielowątkowa:
```java
ExecutorService executorService = Executors.newFixedThreadPool(2);

// Wątek 1: Czyta stdout i analizuje postęp
executorService.submit(() -> readOutputStream(process, statusCallback));

// Wątek 2: Czyta stderr i gromadzi błędy
List<String> errorLines = new ArrayList<>();
executorService.submit(() -> readErrorStream(process, errorLines));

// Oczekiwanie na koniec procesu w wątku głównym
int exitCode = process.waitFor();
```

---

## 🔍 Regex i Parsowanie Postępu

Aby przekazać informację o postępie użytkownikowi, aplikacja musi parsować tekst wyjściowy z `yt-dlp`. W tym celu zdefiniowano wyrażenie regularne:

```java
private static final Pattern PROGRESS_PATTERN = Pattern.compile(
        "\\[download\\]\\s+(\\d+\\.\\d+)%"
);
```

### Jak to działa?
1.  `yt-dlp` regularnie wysyła linie takie jak:
    `[download]  25.3% of 10.50MiB at 1.23MiB/s ETA 00:06`
2.  Wyrażenie regularne wyszukuje frazy `[download]` po której następują białe znaki, a następnie grupa liczb zmiennoprzecinkowych zakończona znakiem `%`.
3.  Za pomocą `Matcher` wyodrębniamy dopasowaną grupę (`25.3`):
    ```java
    Matcher matcher = PROGRESS_PATTERN.matcher(line);
    if (matcher.find()) {
        double progress = Double.parseDouble(matcher.group(1));
        // Przekazanie wartości 25.3 do interfejsu użytkownika
    }
    ```
4.  W przypadku linii startowych lub informacyjnych, które nie zawierają wartości procentowych (np. `[download] Destination: ...`), adapter wysyła status o postępie `0.0` wraz z oryginalnym tekstem wiadomości.

Taka konstrukcja gwarantuje stabilny i responsywny pasek postępu bez ryzyka zawieszenia aplikacji.
