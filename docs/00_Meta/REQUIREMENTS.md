# Wymagania Projektowe 🎯

Niniejszy dokument opisuje wymagania funkcjonalne i niefunkcjonalne, które musi spełniać system **YouTube Video Downloader CLI**, jak również zakres prac wykluczonych z obecnej wersji (Out of Scope).

---

## 🟢 Wymagania Funkcjonalne

Poniższa lista przedstawia zaimplementowane funkcjonalności systemu:

- [x] **Pobieranie wideo po URL:**
  - [x] System musi przyjmować prawidłowy URL wideo z serwisu YouTube (obsługujący protokoły `http://` oraz `https://`).
  - [x] URL musi być walidowany na poziomie wejścia domenowego ([[02_Source_Explanation/domain/model/VideoUrl|VideoUrl]]).
- [x] **Konwersja na Audio:**
  - [x] Możliwość określenia parametru wyjściowego `-a` lub `--audio` do zapisu samej ścieżki dźwiękowej.
  - [x] Wsparcie dla formatów wyjściowych: `MP3`, `M4A`, `WAV`, `FLAC` ([[02_Source_Explanation/domain/model/AudioFormat|AudioFormat]]).
- [x] **Konfiguracja katalogu wyjściowego:**
  - [x] Możliwość wskazania ścieżki zapisu za pomocą parametru `-o` lub `--output`.
  - [x] Domyślny zapis w bieżącym katalogu roboczym (kropka `.`).
  - [x] Automatyczna walidacja ścieżki docelowej: system musi sprawdzić, czy katalog istnieje, czy rzeczywiście jest katalogiem oraz czy aplikacja ma uprawnienia do zapisu.
- [x] **Wizualizacja stanu pobierania:**
  - [x] Real-time progress bar wyświetlany w konsoli z dokładnością procentową do jednego miejsca po przecinku.
  - [x] Informacja o fazie procesu (STARTED, IN_PROGRESS, COMPLETED, FAILED).
  - [x] Bezpieczne czyszczenie linii terminala za pomocą kodu powrotu karetki (`\r`).

---

## ⚙️ Wymagania Niefunkcjonalne

Wymagania techniczne, wydajnościowe i systemowe:

- [x] **Niezależność od Systemu Operacyjnego:**
  - [x] Aplikacja musi uruchamiać się bez przeszkód na systemach Windows, macOS oraz dystrybucjach Linux.
  - [x] Ścieżki do plików wykonywalnych muszą być rozwiązywane w sposób dynamiczny i kompatybilny cross-platformowo.
- [x] **Asynchroniczne przetwarzanie strumieni (Performance):**
  - [x] Odczytywanie danych diagnostycznych (stdout i stderr) z zewnętrznego procesu `yt-dlp` musi odbywać się w osobnych wątkach, aby nie blokować wątku głównego oraz zapobiec zjawisku zakleszczenia buforów systemowych (Deadlock).
- [x] **Wygodne wstrzykiwanie konfiguracji:**
  - [x] Zapewnienie wsparcia dla zmiennej środowiskowej `YTDLP_PATH`, która pozwala zdefiniować absolutną ścieżkę do `yt-dlp` w przypadku braku programu w globalnej zmiennej środowiskowej `PATH`.
- [x] **Stabilność i odporność na awarie (Error Handling):**
  - [x] Każdy błąd zewnętrznego programu `yt-dlp` musi być przechwycony, a komunikat błędu zapisany w strumieniu błędów (`System.err`) zamiast nagłego rzucenia niekontrolowanego wyjątku JVM i ubicia aplikacji z kodem błędu bez wyjaśnienia.

---

## ❌ Poza Zakresem (Out of Scope)

Wskazane funkcjonalności zostały celowo pominięte w projekcie w celu uproszczenia architektury i skupienia się na demonstracji czystego wzorca Ports and Adapters:

- `[ ]` **Pobieranie całych playlist:** Narzędzie obsługuje wyłącznie pobieranie pojedynczych filmów. Przekazanie linku do playlisty pobierze tylko pierwszy film bądź zgłosi błąd w zależności od sposobu interpretacji przez `yt-dlp` (flaga `--no-playlist` wymusza pobranie jednego wideo).
- `[ ]` **Wybór konkretnej rozdzielczości (np. 1080p, 4K):** System automatycznie deleguje jakość do konfiguracji domyślnej `yt-dlp` (która zazwyczaj pobiera najlepszą dostępną jakość audio+video).
- `[ ]` **Graficzny Interfejs Użytkownika (GUI):** Aplikacja jest przeznaczona do użytku wyłącznie w wierszu poleceń (CLI).
- `[ ]` **Wbudowany instalator yt-dlp/ffmpeg:** Użytkownik musi samodzielnie zainstalować wymagane zależności w swoim systemie operacyjnym przed uruchomieniem aplikacji.
