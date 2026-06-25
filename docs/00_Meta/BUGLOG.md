# Dziennik Błędów i Wyzwań Technicznych (Buglog) 🐛

Niniejszy rejestr zawiera analizę najistotniejszych problemów technicznych napotkanych podczas integracji procesów zewnętrznych (`yt-dlp`) oraz konfiguracji środowiska testowego.

---

## 🟥 Błąd 1: Kompatybilność Mockito/ByteBuddy na JDK 25

### Opis błędu
Podczas uruchamiania testów jednostkowych za pomocą Maven na maszynie z zainstalowaną Javą 25 (`mvn test`), budowanie kończy się niepowodzeniem. Błędy występują w klasach testowych opartych na rozszerzeniu Mockito (`MockitoExtension`), głównie w `DownloadCommandTest` oraz `DownloadVideoUseCaseTest`.

### Logi błędów (Stacktrace)
```text
Caused by: java.lang.IllegalStateException: Java 25 (69) is not supported by the current version of Byte Buddy which officially supports Java 24 (68)
    at net.bytebuddy.ClassFileVersion.ofCurrentJar(ClassFileVersion.java:557)
    at net.bytebuddy.utility.OpenedClassReader.ofCurrentClass(OpenedClassReader.java:82)
    at net.bytebuddy.utility.OpenedClassReader.<clinit>(OpenedClassReader.java:61)
    ... 60 more
```

### Szczegółowa analiza
Biblioteka Mockito wykorzystuje pod maską narzędzie Byte Buddy do generowania klas proxy (mocków) w czasie wykonywania testów. Byte Buddy analizuje wersję wirtualnej maszyny (JVM) i format plików klas. 
*   Java 25 (wersja klasy 69) nie była jeszcze oficjalnie wspierana w wersji Byte Buddy zadeklarowanej w `pom.xml` (1.15.11).
*   Ponieważ testy jednostkowe mocno polegają na mockowaniu interfejsów i use case'ów, brak możliwości wygenerowania mocka uniemożliwia przejście testów.

### Rozwiązanie / Obejścia
1.  **Wymuszenie JDK 21 dla testów (Rozwiązanie docelowe):**
    Ustawienie zmiennej środowiskowej `JAVA_HOME` na JDK 21 lub JDK 22 przed wywołaniem Maven. Java 21 to wersja LTS (Long Term Support), dla której projekt został w pełni zoptymalizowany.
2.  **Ignorowanie testów CLI przy budowaniu:**
    Uruchomienie kompilacji z wyłączeniem testu `DownloadCommandTest`, który najbardziej cierpi na tym problemie:
    ```bash
    mvn clean test -Dtest=!DownloadCommandTest
    ```
3.  **Przyszła aktualizacja wersji:**
    Gdy ukaże się stabilna wersja Byte Buddy wspierająca oficjalnie JDK 25 (wersje 1.16+), należy zaktualizować zależność w [[pom.xml]].

---

## 🟨 Wyzwanie 2: Blokowanie strumieni procesu zewnętrznego (Process Hangs)

### Opis problemu
W początkowych wersjach deweloperskich, podczas pobierania długich filmów, proces `yt-dlp` nagle się zawieszał (aplikacja przestawała odpowiadać, a pasek postępu zatrzymywał się w losowym miejscu).

### Analiza przyczyny
Użycie standardowego `Process.waitFor()` bez odpowiedniego opróżniania strumieni wyjściowych. System operacyjny przydziela ograniczony rozmiar bufora (zwykle od 4KB do 64KB) dla strumieni stdout i stderr nowo utworzonego podprocesu.
*   Jeśli podproces zapisze do bufora więcej danych, niż wynosi jego pojemność, a proces nadrzędny (nasza aplikacja w Javie) ich nie odczyta, proces zewnętrzny zostanie zablokowany (będzie czekał na zwolnienie miejsca w buforze).
*   `yt-dlp` generuje bardzo dużo linii tekstu ze szczegółami pobierania, co błyskawicznie przepełniało bufor systemowy.

### Rozwiązanie
Zaimplementowano asynchroniczny odczyt strumieni w klasie [[infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] z użyciem puli wątków `ExecutorService`.
*   Strumień wyjściowy (stdout) jest czytany w dedykowanym wątku roboczym linii po linii w celu ekstrakcji postępu.
*   Strumień błędów (stderr) jest czytany równolegle w drugim wątku roboczym i zapisywany do listy błędów.
*   Dzięki temu bufor systemowy nigdy się nie przepełnia, a proces `yt-dlp` przebiega płynnie od początku do końca.

---

## 🟨 Wyzwanie 3: Przekazywanie znaków nowej linii z yt-dlp

### Opis problemu
Domyślnie `yt-dlp` wypisuje informacje o postępie, nadpisując tę samą linię za pomocą znaku powrotu karetki (`\r`). Buforowany czytnik `BufferedReader.readLine()` w Javie domyślnie czeka na znak nowej linii (`\n`). Powodowało to, że informacje o postępie docierały do aplikacji dopiero po zakończeniu pobierania (lub wcale).

### Rozwiązanie
Do polecenia budowanego w [[infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] dodano jawną flagę `--newline`. Zmusza ona `yt-dlp` do kończenia każdej aktualizacji znakiem końca linii (`\n`), co pozwala metodzie `readLine()` natychmiast wychwycić postęp i przekazać go do [[presentation/cli/ConsoleUI|ConsoleUI]].
