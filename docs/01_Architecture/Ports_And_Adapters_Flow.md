# Przepływ Sterowania i Danych (Ports & Adapters Flow) 🔄

Dokument ten opisuje szczegółową ścieżkę, jaką pokonują dane oraz kontrola (sterowanie) od momentu, gdy użytkownik wpisze polecenie pobrania filmu w konsoli, aż do uruchomienia procesu zewnętrznego `yt-dlp` i odebrania przez użytkownika informacji o pomyślnym pobraniu.

---

## 📈 Diagram Sekwencji Przepływu

Poniższy diagram przedstawia interakcje między komponentami ze wszystkich warstw aplikacji:

```mermaid
sequenceDiagram
    autonumber
    actor Użytkownik as Użytkownik CLI
    participant Main as Main (Composition Root)
    participant Cmd as DownloadCommand (Presentation)
    participant UI as ConsoleUI (Presentation)
    participant UC as DownloadVideoUseCase (Application)
    participant Port as VideoDownloaderPort (Application)
    participant Adapter as YtDlpAdapter (Infrastructure)
    participant Proc as Proces yt-dlp (System OS)

    Użytkownik->>Main: Wywołanie: java -jar ... -o ./dir "https://..."
    Main->>Cmd: execute(args) (obsługiwane przez Picocli)
    
    rect rgb(200, 220, 240)
        Note over Cmd: Warstwa Prezentacji
        Cmd->>Cmd: Walidacja i parsowanie parametrów
        Cmd->>UI: displayStart(url, path, format)
        UI-->>Użytkownik: Wyświetlenie nagłówka w konsoli
    end

    rect rgb(220, 240, 220)
        Note over UC: Warstwa Aplikacji (Use Case)
        Cmd->>UC: execute(DownloadRequest, statusCallback)
        UC->>UC: Walidacja katalogu docelowego (czy istnieje i jest zapisywalny)
    end

    rect rgb(240, 220, 220)
        Note over Adapter: Warstwa Infrastruktury
        UC->>Port: download(Request, statusCallback)
        Note over Port: Wywołanie przechodzi przez Port i trafia do Adaptera
        Adapter->>Adapter: buildCommand(Request)
        Adapter->>UI: Callback: DownloadStatus.started()
        UI-->>Użytkownik: Wyświetlenie "[STARTED] Initializing..."
        
        Adapter->>Proc: Uruchomienie procesu (ProcessBuilder.start())
        
        par Czytanie Outputu w tle (Stdout Thread)
            Proc-->>Adapter: Linia logu z procentami
            Adapter->>Adapter: Dopasowanie Regexem
            Adapter->>UI: Callback: DownloadStatus.inProgress(procent, msg)
            UI-->>Użytkownik: Dynamiczny progress bar (np. 45.5%)
        and Czytanie Błędów w tle (Stderr Thread)
            Proc-->>Adapter: Ewentualne linie błędów
            Adapter->>Adapter: Dodanie błędów do listy tymczasowej
        end
        
        Proc-->>Adapter: Zakończenie działania (exit code)
    end

    alt exitCode == 0 (Sukces)
        Adapter->>UI: Callback: DownloadStatus.completed()
        UI-->>Użytkownik: Wyświetlenie "[COMPLETED]"
        Cmd->>UI: displaySuccess()
        UI-->>Użytkownik: Wyświetlenie "✓ Download completed successfully!"
        Cmd-->>Main: Zwraca kod wyjścia 0
    else exitCode != 0 (Błąd)
        Adapter->>UI: Callback: DownloadStatus.failed(error)
        UI-->>Użytkownik: Wyświetlenie "[FAILED] + szczegóły"
        Cmd->>UI: displayError(msg)
        UI-->>Użytkownik: Wyświetlenie "✗ Error: Download failed"
        Cmd-->>Main: Zwraca kod wyjścia 1
    end
    
    Main->>Użytkownik: Zakończenie działania aplikacji (System.exit)
```

---

## 🔍 Szczegółowy opis krok po kroku

### 1. Inicjalizacja i parsowanie wejścia
Użytkownik wywołuje aplikację w konsoli. Klasa [[02_Source_Explanation/Main|Main]] inicjalizuje Picocli i przekazuje mu argumenty. Picocli wstrzykuje te parametry do pól klasy [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]].

### 2. Konwersja na typy domenowe
Wewnątrz metody `call()` klasy `DownloadCommand` surowe dane tekstowe są konwertowane na obiekty domenowe:
*   URL w postaci Stringa staje się bezpiecznym obiektem [[02_Source_Explanation/domain/model/VideoUrl|VideoUrl]] (który natychmiast sprawdza swoją poprawność).
*   Ścieżka do katalogu jest mapowana na obiekt `java.nio.file.Path`.
*   Parametr audio jest mapowany na enum [[02_Source_Explanation/domain/model/AudioFormat|AudioFormat]].
*   Następnie tworzony jest immutable (niezmienny) obiekt [[02_Source_Explanation/domain/model/DownloadRequest|DownloadRequest]].

### 3. Walidacja w warstwie biznesowej
`DownloadCommand` przekazuje żądanie pobrania do use case'u [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]] wraz z wyrażeniem lambda przekierowującym statusy do `ConsoleUI`. Use Case wykonuje krytyczną biznesowo walidację: sprawdza fizyczne istnienie ścieżki zapisu oraz uprawnienia do zapisu. W przypadku niepowodzenia rzuca wyjątek `DownloadException`, nie uruchamiając w ogóle procesu pobierania.

### 4. Przejście przez Port
Use Case wywołuje metodę `download` na interfejsie portu [[02_Source_Explanation/application/port/VideoDownloaderPort|VideoDownloaderPort]]. Zgodnie z zasadą Dependency Inversion, Use Case wywołuje abstrakcję, nie wiedząc, jak proces zostanie przeprowadzony pod maską.

### 5. Wykonanie w Adapterze i uruchomienie yt-dlp
Kontrolę przejmuje [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] (nasz adapter infrastrukturalny). 
*   Adapter wysyła status `STARTED` przez callback do konsoli.
*   Adapter buduje polecenie systemowe i uruchamia proces zewnętrzny `ProcessBuilder`.
*   Uruchamiana jest pula wątków do jednoczesnego czytania wyjścia (stdout) i błędów (stderr).

### 6. Dynamiczna pętla statusów (Real-time Feedback)
W trakcie trwania procesu `yt-dlp` na bieżąco wysyła logi. Wątek czytający stdout w adapterze przechwytuje je, wyciąga procenty i natychmiast wysyła status `IN_PROGRESS` z wartością liczbową. Strumień ten przechodzi z powrotem do [[02_Source_Explanation/presentation/cli/ConsoleUI|ConsoleUI]], który rysuje pasek postępu w terminalu, dając użytkownikowi natychmiastową informację zwrotną.

### 7. Finalizacja procesu
Po zakończeniu procesu systemowego sprawdzany jest kod wyjścia (exit code). Adapter tłumaczy kody systemowe na obiekty domenowe (`DownloadStatus.completed()` lub `DownloadStatus.failed()`) i przesyła je do konsoli, kończąc pomyślnie lub raportując błąd.
