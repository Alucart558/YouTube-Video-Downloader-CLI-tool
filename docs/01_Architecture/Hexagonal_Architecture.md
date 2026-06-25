# Architektura Heksagonalna (Ports & Adapters) ⬢

Projekt **YouTube Video Downloader CLI** opiera się na **Architekturze Heksagonalnej** (znanej również jako wzorzec *Ports and Adapters*). Choć aplikacja jest relatywnie mała, zastosowanie tego wzorca niesie ze sobą ogromne korzyści edukacyjne oraz praktyczne.

---

## 🔌 Analogia: Gniazdko i Wtyczka

Najprostszym sposobem na zrozumienie architektury heksagonalnej jest wyobrażenie sobie **gniazdka elektrycznego (Portu)** oraz **wtyczki (Adaptera)**:
*   **Gniazdko (Port)** znajduje się w ścianie (wewnątrz naszej aplikacji). Określa ono kontrakt techniczny (np. napięcie 230V, kształt otworów), ale nie wie, co zostanie do niego podłączone.
*   **Wtyczka (Adapter)** to dowolne urządzenie zewnętrzne (np. ładowarka do telefonu, suszarka, odkurzacz), które dostosowuje się do standardu gniazdka.

Dzięki temu gniazdko jest niezależne od podłączonego urządzenia. Jeśli ładowarka się zepsuje, nie musisz wymieniać gniazdka ani instalacji elektrycznej w ścianie – wymieniasz tylko wtyczkę (adapter).

---

## 🧱 Podział na Warstwy i Zależności

Aplikacja jest podzielona na cztery wyraźne warstwy. Złotą zasadą jest to, że **zależności zawsze kierują się do wewnątrz** – kod biznesowy w środku nie wie nic o bazie danych, sieci, systemie operacyjnym czy interfejsie CLI.

```mermaid
graph TD
    Presentation[Warstwa Prezentacji: CLI / ConsoleUI] -->|wywołuje| Application[Warstwa Aplikacji: Use Case]
    Application -->|używa| Domain[Warstwa Domeny: Modele]
    Infrastructure[Warstwa Infrastruktury: YtDlpAdapter] -->|implementuje| Port[Warstwa Aplikacji: Port Interface]
    Application -.->|definiuje| Port
```

Kierunek zależności wygląda następująco:
$$\text{Presentation} \rightarrow \text{Application} \rightarrow \text{Domain} \leftarrow \text{Infrastructure}$$

### 1. Warstwa Domeny (Domain Layer) — Serce Heksagonu
Zawiera czystą logikę biznesową. Jest całkowicie odizolowana – nie zależy od żadnych innych warstw ani zewnętrznych bibliotek (poza standardową biblioteką Javy).
*   **Reprezentanci:** `VideoUrl`, `AudioFormat`, `DownloadRequest`, `DownloadStatus`.
*   **Dlaczego to ważne:** Zmiana biblioteki do CLI czy systemu operacyjnego nie ma prawa wpłynąć na to, jak definiujemy pojęcie "adresu URL filmu" czy "statusu pobierania".

### 2. Warstwa Aplikacji (Application Layer) — Dyrygent
Orkiestruje wykonanie logiki biznesowej. Tutaj znajdują się przypadki użycia (Use Cases) oraz interfejsy portów.
*   **Reprezentanci:** 
    *   **Port:** [[02_Source_Explanation/application/port/VideoDownloaderPort|VideoDownloaderPort]] – to jest nasze "gniazdko". Definiuje ono kontrakt: *"Każdy, kto chce pobierać wideo, musi przyjąć żądanie i callback statusu"*.
    *   **Use Case:** [[02_Source_Explanation/application/usecase/DownloadVideoUseCase|DownloadVideoUseCase]] – koordynuje proces. Waliduje uprawnienia do katalogu docelowego i wywołuje port.

### 3. Warstwa Infrastruktury (Infrastructure Layer) — Detale Techniczne
To zewnętrzny świat, czyli nasze "wtyczki". Implementuje porty zdefiniowane w warstwie aplikacji.
*   **Reprezentant:** [[02_Source_Explanation/infrastructure/adapter/YtDlpAdapter|YtDlpAdapter]] – adapter, który "wtyka się" do portu `VideoDownloaderPort` i realizuje pobieranie za pomocą narzędzia systemowego `yt-dlp`.
*   **Korzyść:** Jeśli postanowimy zrezygnować z `yt-dlp` na rzecz natywnego pobierania w Javie, tworzymy po prostu nowy adapter `JavaNativeDownloaderAdapter`, który implementuje `VideoDownloaderPort`. Warstwy aplikacji i domeny nie zostaną zmienione nawet o jedną linijkę!

### 4. Warstwa Prezentacji (Presentation Layer) — Punkt Wejścia
Interfejs użytkownika, który wyzwala przypadki użycia.
*   **Reprezentanci:** [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]] (Picocli) oraz [[02_Source_Explanation/presentation/cli/ConsoleUI|ConsoleUI]].
*   **Korzyść:** Podobnie jak z infrastrukturą, jeśli zechcemy dodać okienkowe GUI, tworzymy po prostu nowy pakiet prezentacji, który wywołuje ten sam `DownloadVideoUseCase`.

---

## ⚖️ Korzyści z Architektury w Małym Projekcie

Można zadać pytanie: *Po co stosować tak skomplikowaną strukturę w prostym pobieraczu z YouTube?*
1.  **Maksymalna Testowalność (Testability):** Ponieważ use case zależy od interfejsu portu, możemy w testach błyskawicznie podstawić mocka portu (`Mockito.mock(VideoDownloaderPort.class)`). Przetestowanie logiki walidacji katalogów i obsługi błędów nie wymaga instalowania `yt-dlp` ani pobierania czegokolwiek z internetu.
2.  **Zasada Odwrócenia Zależności (Dependency Inversion):** To aplikacja narzuca warunki. `YtDlpAdapter` zależy od interfejsu zdefiniowanego w warstwie aplikacji. Dzięki temu to domena decyduje o kształcie API, a nie szczegóły techniczne zewnętrznych narzędzi.
3.  **Łatwość Refaktoryzacji:** Separacja CLI (Picocli) od samej operacji pobierania pozwala na łatwą zmianę sposobu interakcji z użytkownikiem bez obaw o uszkodzenie kodu pobierającego.
