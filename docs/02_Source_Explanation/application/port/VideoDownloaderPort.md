# Wyjaśnienie Kodu: application/port/VideoDownloaderPort.java 🔌

Interfejs `VideoDownloaderPort` to **Port Wyjściowy (Output Port)** w architekturze heksagonalnej. Definiuje on standard kontraktu dla dowolnego zewnętrznego adaptera, który ma realizować fizyczne pobieranie plików.

---

## 📄 Kod źródłowy (`VideoDownloaderPort.java`)

```java
package com.youtube.downloader.application.port;

import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.util.function.Consumer;

/**
 * Port interface for downloading videos.
 * This is the boundary between the application core and the infrastructure layer.
 * Implementations will use external tools like yt-dlp to perform actual downloads.
 */
public interface VideoDownloaderPort {

    /**
     * Downloads a video based on the provided request.
     *
     * @param request the download request containing URL, output directory, and format
     * @param statusCallback callback to report download progress and status updates
     * @throws DownloadException if the download fails
     */
    void download(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException;
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 13:** Deklaracja interfejsu `VideoDownloaderPort`. W architekturze heksagonalnej porty są zawsze interfejsami (lub klasami abstrakcyjnymi) zlokalizowanymi wewnątrz rdzenia aplikacji (warstwa `application.port`).
*   **Linia 22:** Definicja metody `download`:
    *   `request` – wejściowy obiekt parametrów pobierania typu [[02_Source_Explanation/domain/model/DownloadRequest|DownloadRequest]].
    *   `statusCallback` – callback oparty na standardowym interfejsie funkcyjnym Javy **`Consumer<DownloadStatus>`**. Służy do asynchronicznego przekazywania aktualnego stanu i postępu pobierania (np. 15.3%, 50.0%) wstecz do wywołującego.
    *   `throws DownloadException` – kontrakt wymusza na dowolnym adapterze, aby wszelkie wewnętrzne, techniczne błędy (np. brak połączenia sieciowego, błędy zapisu na dysku) były tłumaczone i rzucane jako wyjątek domenowy [[02_Source_Explanation/application/port/DownloadException|DownloadException]].

---

## 💡 Rola Portu w Architekturze

1.  **Granica Heksagonu (Boundary):**
    Port ten wyznacza granicę, przez którą logika biznesowa komunikuje się ze światem zewnętrznym (np. systemem operacyjnym czy internetem).
2.  **Odwrócenie Zależności (Dependency Inversion):**
    Zamiast sytuacji, w której nasza aplikacja zależy od biblioteki/programu pobierającego, to program pobierający (adapter) musi dostosować się do wymagań portu zdefiniowanego przez aplikację.
3.  **Wielowątkowość i Callback:**
    Użycie `Consumer<DownloadStatus>` pozwala na decoupled (odłączoną) komunikację. Adapter może wykonywać pobieranie w osobnym wątku systemowym i w dowolnym momencie powiadamiać konsolę o zmianie stanu, wywołując po prostu `statusCallback.accept(status)`. Dzięki temu rdzeń aplikacji nie jest zablokowany i nie musi aktywnie odpytywać (odpytywanie typu polling) o status.
