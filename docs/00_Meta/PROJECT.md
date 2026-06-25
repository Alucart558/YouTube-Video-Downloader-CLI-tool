# Przegląd Projektu 📋

Projekt **YouTube Video Downloader CLI** to nowoczesna, wydajna i modularna aplikacja konsolowa (CLI) napisana w języku **Java 21**, służąca do pobierania materiałów wideo z serwisu YouTube oraz automatycznego wyodrębniania ścieżki dźwiękowej do popularnych formatów audio.

Głównym założeniem projektu było stworzenie narzędzia odpornego na zmiany bibliotek zewnętrznych, wysoce testowalnego i łatwego do rozbudowy. Cel ten osiągnięto poprzez rezygnację z tradycyjnego podejścia wielowarstwowego na rzecz **Architektury Heksagonalnej** (znanej również jako wzorzec *Ports and Adapters*).

---

## 🛠️ Stos Technologiczny

Projekt bazuje na sprawdzonych, nowoczesnych technologiach w ekosystemie Javy:

| Komponent | Wybrana Technologia | Opis / Rola w systemie |
| :--- | :--- | :--- |
| **Rdzeń językowy** | Java 21+ | Użycie nowoczesnych funkcji języka, w tym wbudowanego wsparcia dla typów niezmiennych (records/final classes) oraz współbieżności. |
| **Zarządzanie projektem** | Maven 3.6+ | Definiuje cykl życia budowania, zależności oraz generowanie raportów pokrycia kodu (Jacoco). |
| **Parsowanie argumentów** | Picocli 4.7.5 | Biblioteka ułatwiająca budowanie CLI, autodetekcję typów i generowanie stron pomocy (`--help`). |
| **Silnik pobierania** | `yt-dlp` | Zewnętrzne, wiodące narzędzie CLI napisane w Pythonie, regularnie aktualizowane, gwarantujące stabilność pobierania z YouTube. |
| **Testowanie jednostkowe** | JUnit 5 | Standardowy framework do uruchamiania asercji i organizacji testów. |
| **Biblioteka asercji** | AssertJ 3.25 | Dostarcza czytelne i płynne asercje w testach (np. `assertThat(...).isEqualTo(...)`). |
| **Mockowanie** | Mockito 5.15 & ByteBuddy | Umożliwia izolowanie testów biznesowych od interfejsów systemowych i zewnętrznych bibliotek. |

---

## ✨ Główne Funkcje

*   **Pobieranie wideo:** Ściąganie wideo w oryginalnej jakości z YouTube pod wskazany adres URL.
*   **Konwersja audio:** Opcjonalne wyodrębnienie dźwięku z wideo bezpośrednio po pobraniu do formatów: `MP3`, `M4A`, `WAV` lub `FLAC`.
*   **Monitorowanie postępu w czasie rzeczywistym:** Wyświetlanie animowanego paska postępu w konsoli (`[=====>  ] 45.3%`) wraz z prędkością oraz szacowanym czasem (ETA).
*   **Wykrywanie środowiska systemowego:** Automatyczna lokalizacja pliku wykonywalnego `yt-dlp` na systemach Windows (`yt-dlp.exe`) oraz Unix-like, z możliwością nadpisania ścieżki za pomocą zmiennej środowiskowej `YTDLP_PATH`.
*   **Niezależność warstw:** Czyste odseparowanie logiki biznesowej od sposobu prezentacji (CLI) i sposobu pobierania (`yt-dlp`), co ułatwia np. zamianę interfejsu konsolowego na aplikację okienkową GUI.

---

## 🔗 Powiązane dokumenty:
*   Zobacz wymagania szczegółowe w [[REQUIREMENTS]]
*   Poznaj architekturę w [[01_Architecture/Hexagonal_Architecture|Hexagonal Architecture]]
*   Dowiedz się więcej o integracji z narzędziem pobierającym w [[01_Architecture/YtDlp_Integration|YtDlp Integration]]
