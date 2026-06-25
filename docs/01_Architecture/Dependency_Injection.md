# Wstrzykiwanie Zależności (Dependency Injection) 💉

Wstrzykiwanie zależności (DI) to wzorzec projektowy polegający na przekazywaniu obiektów, od których zależy dana klasa, zamiast samodzielnego ich tworzenia przez tę klasę. Zapobiega to silnemu powiązaniu komponentów i zwiększa testowalność.

W projekcie **YouTube Video Downloader CLI** zastosowano podejście **ręcznego wstrzykiwania zależności (Manual DI)** w klasie [[02_Source_Explanation/Main|Main.java]].

---

## 🧐 Dlaczego Ręczne DI zamiast Spring/Guice?

W nowoczesnych aplikacjach biznesowych standardem jest korzystanie z gotowych kontenerów DI, takich jak Spring IoC czy Google Guice. Jednak w przypadku aplikacji konsolowych (CLI) niesie to za sobą spore wady:

### 1. Wydajność i Czas Startu (Startup Time)
Aplikacje CLI są uruchamiane na żądanie użytkownika i powinny zakończyć działanie jak najszybciej. Spring podczas startu wykonuje skanowanie classpath (szukanie adnotacji `@Component`), analizuje graf zależności za pomocą refleksji oraz inicjalizuje setki klas pomocniczych. Może to wydłużyć czas startu od 1 do nawet 5 sekund. 
Dzięki ręcznemu DI start naszej aplikacji trwa **kilka milisekund**.

### 2. Rozmiar Pliku Wyjściowego (Fat JAR Size)
Brak Spring Framework oznacza brak dziesiątek megabajtów dodatkowych zależności. Wynikowy plik JAR (z wbudowanym Picocli) zajmuje około **3 MB**, co ułatwia jego dystrybucję.

### 3. Prostota i Kontrola
Graf obiektów w naszej aplikacji jest bardzo mały i prosty. Konfigurowanie skomplikowanego frameworka do powiązania 5 klas produkcyjnych byłoby podręcznikowym przykładem nadmiarowości inżynieryjnej (Overengineering).

---

## 🧬 Przepływ Powiązań (Wiring Flow)

Wszystkie zależności w aplikacji są wstrzykiwane przez **konstruktor**. Klasa [[02_Source_Explanation/Main|Main]] działa jako tzw. *Composition Root* (miejsce kompozycji systemu).

Oto jak wygląda kod wiążący poszczególne warstwy w metodzie `main`:

```java
// 1. Tworzymy adapter infrastruktury (detal techniczny)
String ytDlpPath = detectYtDlpExecutable();
YtDlpAdapter videoDownloader = new YtDlpAdapter(ytDlpPath);

// 2. Wstrzykujemy adapter (jako interfejs portu) do logiki biznesowej
DownloadVideoUseCase downloadVideoUseCase = new DownloadVideoUseCase(videoDownloader);

// 3. Inicjalizujemy warstwę prezentacji i wstrzykujemy do niej logikę biznesową oraz konsolę
ConsoleUI consoleUI = new ConsoleUI();
DownloadCommand downloadCommand = new DownloadCommand(downloadVideoUseCase, consoleUI);
```

W postaci graficznej przepływ powiązań wygląda tak:

```mermaid
graph TD
    Main[Main Composition Root] -->|tworzy i wstrzykuje| YtDlp[YtDlpAdapter]
    Main -->|wstrzykuje YtDlp do| UseCase[DownloadVideoUseCase]
    Main -->|tworzy| UI[ConsoleUI]
    Main -->|wstrzykuje UseCase i UI do| Command[DownloadCommand]
```

---

## 🧪 Wpływ na Testowalność

Wstrzykiwanie zależności przez konstruktor drastycznie ułatwia testowanie kodu. Spójrzmy na klasę [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]]:

```java
public class DownloadVideoUseCase {
    private final VideoDownloaderPort videoDownloader;

    public DownloadVideoUseCase(VideoDownloaderPort videoDownloader) {
        this.videoDownloader = Objects.requireNonNull(videoDownloader);
    }
}
```

Dzięki temu, że zależność `videoDownloader` jest przekazywana z zewnątrz, w teście jednostkowym możemy łatwo dostarczyć atrapę (mock) implementującą `VideoDownloaderPort`, nie dotykając w ogóle integracji z procesami systemowymi:

```java
// Test jednostkowy w JUnit 5 / Mockito
@ExtendWith(MockitoExtension.class)
class DownloadVideoUseCaseTest {

    @Mock
    private VideoDownloaderPort mockPort; // Nasz sztuczny port

    @Test
    void shouldExecuteSuccessfully() {
        // Wstrzykujemy mocka przez konstruktor
        DownloadVideoUseCase useCase = new DownloadVideoUseCase(mockPort);
        
        // Wykonanie i weryfikacja
        ...
    }
}
```

Gdyby klasa `DownloadVideoUseCase` tworzyła obiekt `YtDlpAdapter` wewnątrz swojego konstruktora (`this.videoDownloader = new YtDlpAdapter()`), przetestowanie jej w izolacji byłoby niemożliwe.
