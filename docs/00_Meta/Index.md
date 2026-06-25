# Master Knowledge Index 🧭

Witaj w bazie wiedzy projektu **YouTube Video Downloader CLI**! Jest to dokumentacja zorganizowana w stylu wiki (Obsidian), pozwalająca na łatwą nawigację za pomocą powiązań między pojęciami, architekturą i kodem źródłowym.

Aplikacja jest napisanym w Javie 21 narzędziem konsolowym do pobierania wideo oraz wyodrębniania audio z serwisu YouTube. Do pobierania wykorzystuje popularny program `yt-dlp`. Całość została zaprojektowana w oparciu o zasady **architektury heksagonalnej (Ports & Adapters)** oraz **SOLID**.

---

## 📂 Sekcje Dokumentacji

### 1. 00_Meta — Metadane i Organizacja Projektu
*   [[PROJECT]] – Ogólny opis projektu, cele i stos technologiczny.
*   [[REQUIREMENTS]] – Funkcjonalne, niefunkcjonalne wymagania oraz to, co leży poza zakresem (Out of Scope).
*   [[ROADMAP]] – Przegląd etapów rozwoju projektu oraz kierunki na przyszłość.
*   [[STATE]] – Aktualny stan realizacji MVP, pokrycie testami i statystyki kodu.
*   [[BUGLOG]] – Dziennik napotkanych problemów technicznych (w tym konfiguracja testów na JDK 25).

### 2. 01_Architecture — Architektura i Integracje
*   [[Hexagonal_Architecture]] – Dlaczego architektura heksagonalna i jak dzieli nasz kod na warstwy.
*   [[YtDlp_Integration]] – Szczegóły integracji z `yt-dlp` za pomocą `ProcessBuilder` i asynchronicznych strumieni.
*   [[Dependency_Injection]] – Ręczne wstrzykiwanie zależności w klasie `Main` bez użycia frameworków typu Spring.
*   [[Testing_Strategy]] – Strategia testowania jednostkowego, integracyjnego i behawioralnego z Mockito.
*   [[Ports_And_Adapters_Flow]] – Przepływ danych i kontroli (od polecenia CLI do procesu systemowego).
*   [[Architecture_Contrast]] – Porównanie podejścia modułowego ze "złym" podejściem monolitycznym (Big Ball of Mud).
*   [[Q&A]] – Najczęściej zadawane pytania projektowe i architektoniczne.

### 3. 02_Source_Explanation — Wyjaśnienie Kodu (Linijka po Linijce)
*   [[Main]] – Klasa uruchomieniowa, wykrywanie systemu operacyjnego i DI.
*   **Warstwa Domeny (Domain Layer):**
    *   [[domain/model/AudioFormat]] – Dostępne formaty wyjściowe audio (MP3, M4A itp.).
    *   [[domain/model/VideoUrl]] – Type-safe URL z wbudowaną walidacją.
    *   [[domain/model/DownloadRequest]] – Immutable request gromadzący parametry pobierania.
    *   [[domain/model/DownloadStatus]] – Maszyna stanów i poziom postępu pobierania.
*   **Warstwa Aplikacji (Application Layer):**
    *   [[application/port/VideoDownloaderPort]] – Interfejs portu (abstrakcja wyjściowa).
    *   [[application/port/DownloadException]] – Specjalizowany wyjątek biznesowy.
    *   [[application/usecase/DownloadVideoUseCase]] – Use case orkiestrujący pobranie i walidujący ścieżki.
*   **Warstwa Infrastruktury (Infrastructure Layer):**
    *   [[infrastructure/adapter/YtDlpAdapter]] – Adapter łączący nas z procesem `yt-dlp`.
*   **Warstwa Prezentacji (Presentation Layer):**
    *   [[presentation/cli/ConsoleUI]] – Obsługa rysowania paska postępu ANSI w terminalu.
    *   [[presentation/cli/DownloadCommand]] – Definicja parametrów Picocli i obsługa wejścia CLI.
*   **Zarządzanie Projektem:**
    *   [[pom.xml]] – Struktura zależności Maven, konfiguracja Jacoco i budowanie fat JAR.

---

## 📈 Jak czytać tę dokumentację?
1. Jeśli chcesz poznać **cele projektu**, zacznij od [[PROJECT]].
2. Jeśli interesuje Cię **dlaczego kod jest tak podzielony**, przejdź do [[Hexagonal_Architecture]].
3. Jeśli chcesz zobaczyć **jak działa konkretny plik**, przejdź bezpośrednio do jego odpowiednika w sekcji [[02_Source_Explanation/Main|Wyjaśnienie Kodu]].
