# Krok Po Kroku (Roadmap) 🗺️

Projekt **YouTube Video Downloader CLI** powstał w sposób iteracyjny, kładąc szczególny nacisk na podejście **Test-Driven Development (TDD)** oraz izolację domeny biznesowej od szczegółów technologicznych. Poniżej przedstawiono zrealizowane fazy oraz plany na przyszły rozwój narzędzia.

---

## 📅 Zrealizowane Fazy

### 🟢 Faza 1: Domain & Application (Rdzeń Biznesowy)
W tym kroku zbudowano szkielet aplikacji wolny od jakichkolwiek zależności zewnętrznych. Skupiono się na definicji problemu biznesowego.
*   **Kluczowe rezultaty:**
    *   Definicja struktur danych (Value Objects): [[02_Source_Explanation/domain/model/VideoUrl|VideoUrl]] z walidacją, [[02_Source_Explanation/domain/model/AudioFormat|AudioFormat]] i [[02_Source_Explanation/domain/model/DownloadRequest|DownloadRequest]].
    *   Implementacja maszyny stanów w [[02_Source_Explanation/domain/model/DownloadStatus|DownloadStatus]] (zarządzanie krokami pobierania).
    *   Utworzenie interfejsu portu [[02_Source_Explanation/application/port/VideoDownloaderPort|VideoDownloaderPort]] stanowiącego granicę heksagonu.
    *   Stworzenie klasy use case [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]], która odpowiada za orkiestrację przepływu i walidację katalogów.
*   **Testy:** 21 testów jednostkowych weryfikujących zachowanie domeny oraz walidację katalogów (z mockowaniem portu).

### 🟢 Faza 2: Infrastructure (Adapter Yt-Dlp)
W tym kroku zaimplementowano integrację z fizycznym systemem operacyjnym oraz narzędziem `yt-dlp`.
*   **Kluczowe rezultaty:**
    *   Utworzenie klasy [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] implementującej `VideoDownloaderPort`.
    *   Implementacja mechanizmu `ProcessBuilder` do uruchamiania poleceń konsolowych.
    *   Wprowadzenie asynchronicznego odczytu stdout/stderr z użyciem `ExecutorService` w celu unikania deadlocków.
    *   Dodanie wyrażeń regularnych do parsowania tekstu wyjściowego i dynamicznej aktualizacji stanu procentowego.
*   **Testy:** Dodano 10 nowych testów sprawdzających parser regex oraz zachowanie adaptera w przypadku braku pliku wykonywalnego.

### 🟢 Faza 3: Presentation & Wiring (CLI i Integracja)
Ostatni etap budowy MVP, polegający na dostarczeniu interfejsu użytkownika i połączeniu wszystkich komponentów w działającą aplikację.
*   **Kluczowe rezultaty:**
    *   Integracja z biblioteką **Picocli** do przetwarzania argumentów CLI w klasie [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]].
    *   Utworzenie klasy wizualnej [[02_Source_Explanation/presentation/cli/ConsoleUI|ConsoleUI]] rysującej pasek postępu z kolorami ANSI.
    *   Implementacja klasy [[02_Source_Explanation/Main|Main]] jako kompozytora systemu – to tutaj odbywa się autodetekcja środowiska i ręczne wstrzykiwanie zależności (Manual DI).
*   **Testy:** Dodano 11 testów jednostkowych dla `ConsoleUI`. Napisano 9 testów dla `DownloadCommand` (wymagających JDK 21 z powodu problemów Mockito na JDK 25).

---

## 🔮 Plany na Przyszłość (Roadmap 2.0)

Wprowadzenie poniższych funkcjonalności pozwoli rozbudować aplikację bez konieczności modyfikacji jej jądra (warstwy domeny i aplikacji), co udowadnia siłę architektury heksagonalnej:

### 1. Budowanie do Obrazu Natywnego (GraalVM Native Image)
*   **Cel:** Eliminacja narzutu startowego maszyny wirtualnej Java (JVM) w celu przyspieszenia działania CLI.
*   **Dlaczego warto:** Narzędzia CLI powinny startować natychmiastowo. Kompilacja do obrazu natywnego (np. za pomocą wtyczki `native-image-maven-plugin`) pozwoli wygenerować samodzielny plik wykonywalny o wielkości kilkunastu megabajtów startujący w milisekundach.

### 2. Pobieranie Playlista / Praca Wsadowa (Batch Downloading)
*   **Cel:** Umożliwienie użytkownikowi przekazania linku do playlisty lub pliku tekstowego z listą adresów URL.
*   **Wpływ na kod:** Wymaga dodania nowego use case (np. `DownloadPlaylistUseCase`) oraz ewentualnego rozszerzenia portu `VideoDownloaderPort` o obsługę kolekcji żądań.

### 3. Alternatywny Adapter Pobierania (np. Java-Native Downloader)
*   **Cel:** Pobieranie plików bezpośrednio przez strumienie HTTP w Javie dla prostych witryn, bez potrzeby posiadania `yt-dlp`.
*   **Wpływ na kod:** Utworzenie klasy np. `HttpNativeDownloaderAdapter` implementującej `VideoDownloaderPort`. Wstrzyknięcie jej w klasie `Main` zamiast `YtDlpAdapter` – reszta aplikacji (use case, CLI) nie ulegnie żadnej zmianie!
