# Pytania i Odpowiedzi (Q&A) ❓

Dokument ten zbiera najczęstsze pytania architektoniczne i projektowe dotyczące rozwoju aplikacji **YouTube Video Downloader CLI**.

---

## ❓ Dlaczego używamy zewnętrznego procesu `yt-dlp` zamiast gotowych bibliotek Java?

### Odpowiedź:
YouTube regularnie (nawet kilka razy w miesiącu) zmienia swoje wewnętrzne mechanizmy serwowania wideo, aby utrudnić automatyczne pobieranie i zapobiec przeciążeniom serwerów.
*   **Problem z bibliotekami Java:** Większość bibliotek Java służących do pobierania z YouTube (np. `YoutubeDownloader` czy porty z innych języków) jest rzadko aktualizowana. Gdy YouTube zmienia algorytm podpisu (signature cipher), biblioteki te natychmiast przestają działać, a użytkownicy muszą czekać miesiącami na poprawki.
*   **Przewaga `yt-dlp`:** Jest to najpopularniejsze, otwartoźródłowe narzędzie CLI (napisane w Pythonie), które jest wspierane przez ogromną społeczność i aktualizowane w ciągu godzin od dowolnej zmiany po stronie YouTube.
*   **Podejście architektoniczne:** Poprzez opakowanie `yt-dlp` w klasie [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]], uzyskujemy maksymalną stabilność. Nawet jeśli YouTube zmieni swoje API, wystarczy zaktualizować program `yt-dlp` w systemie operacyjnym (`yt-dlp -U`), a nasza aplikacja w Javie będzie działać dalej bez konieczności rekompilacji!

---

## ❓ Dlaczego wybrano akurat Picocli do parsowania CLI?

### Odpowiedź:
**Picocli** jest wiodącym standardem w świecie Javy do budowania nowoczesnych interfejsów konsolowych.
1.  **Deklaratywne podejście:** Pozwala na konfigurowanie argumentów, opcji i opisów za pomocą prostych adnotacji (takich jak `@Command`, `@Option`, `@Parameters`), co widać w klasie [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]].
2.  **Generowanie pomocy i autouzupełnianie:** Picocli automatycznie tworzy profesjonalne ekrany pomocy (`--help`) z kolorowaniem tekstu oraz wspiera generowanie skryptów autouzupełniania dla powłok bash/zsh.
3.  **Wsparcie dla GraalVM:** Picocli posiada wbudowany procesor adnotacji (`picocli-codegen`), który w czasie kompilacji generuje pliki konfiguracyjne dla refleksji GraalVM. Ułatwia to kompilację kodu do natywnego obrazu binarnego.
4.  **Brak zależności zewnętrznych:** Biblioteka mieści się w jednym pliku JAR i nie wprowadza dodatkowych, zbędnych zależności.

---

## ❓ Jak aplikacja radzi sobie z różnicami w ścieżkach yt-dlp na Windows vs Linux/macOS?

### Odpowiedź:
Różnice w uruchamianiu procesów na różnych systemach operacyjnych są rozwiązywane dynamicznie w klasie [[02_Source_Explanation/Main|Main]] podczas startu aplikacji.

Zastosowano trzystopniową strategię wyszukiwania pliku wykonywalnego:
1.  **Zmienna Środowiskowa (`YTDLP_PATH`):**
    Aplikacja najpierw sprawdza, czy użytkownik zdefiniował zmienną środowiskową `YTDLP_PATH`. Jeśli tak, używa tej absolutnej ścieżki (np. `C:\tools\yt-dlp.exe`). Jest to idealne rozwiązanie, gdy program nie jest zainstalowany globalnie.
2.  **Platform-Specific Auto-Detection:**
    Jeśli zmienna nie jest ustawiona, aplikacja pobiera informację o systemie operacyjnym za pomocą `System.getProperty("os.name")`.
    *   Jeśli system to **Windows**, program próbuje najpierw odpytać o plik `yt-dlp.exe`. Wywoływany jest próbny miniproces w celu zweryfikowania, czy plik jest wykonywalny i dostępny na systemowej ścieżce `PATH`.
    *   Jeśli próba z `yt-dlp.exe` się nie powiedzie, system próbuje użyć domyślnej nazwy `yt-dlp`.
3.  **Fallback:**
    Na systemach Linux/macOS oraz jako ostateczne wyjście na Windows, aplikacja próbuje po prostu wywołać `yt-dlp`, zakładając, że znajduje się on w systemowej zmiennej `PATH` użytkownika.

Dzięki temu kod pozostaje elastyczny i działa "out of the box" na każdym popularnym systemie operacyjnym.
