# Wyjaśnienie Kodu: application/port/DownloadException.java ⚠️

Klasa `DownloadException` to dedykowany wyjątek domenowy/aplikacyjny. Stanowi część warstwy aplikacji i służy do reprezentowania wszelkich błędów powstałych podczas procesu pobierania materiałów wideo lub audio.

---

## 📄 Kod źródłowy (`DownloadException.java`)

```java
package com.youtube.downloader.application.port;

public class DownloadException extends Exception {

    public DownloadException(String message) {
        super(message);
    }

    public DownloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 1:** Definicja pakietu `com.youtube.downloader.application.port`. Wyjątek ten leży na granicy heksagonu, dzięki czemu może być używany zarówno przez warstwę aplikacji, jak i prezentacji oraz infrastruktury.
*   **Linia 3:** Deklaracja klasy dziedziczącej po standardowej klasie `Exception` (jest to tzw. *checked exception* – wyjątek kontrolowany). Wymusza to na programiście jawną obsługę błędów w bloku `try-catch` lub przekazanie go dalej za pomocą klauzuli `throws`.
*   **Linie 5-7 (Konstruktor z komunikatem):** Przyjmuje opisową informację o błędzie (np. `"Output directory does not exist"`). Przekazuje ją do konstruktora klasy nadrzędnej `super(message)`.
*   **Linie 9-11 (Konstruktor z komunikatem i przyczyną):** Pozwala na zawijanie wyjątków niskopoziomowych (technicznych) w wyjątek biznesowy (wzorzec *Exception Chaining*). Przyjmuje komunikat oraz oryginalny obiekt błędu `Throwable` (np. `IOException` rzucony przez `ProcessBuilder`). Przekazuje je wyżej za pomocą `super(message, cause)`.

---

## 💡 Dlaczego dedykowany wyjątek zamiast standardowych?

1.  **Odseparowanie szczegółów technicznych (Abstraction):**
    Gdybyśmy pozwolili na propagowanie wyjątków takich jak `IOException` czy `InterruptedException` bezpośrednio do warstwy prezentacji (CLI), uzależnilibyśmy interfejs użytkownika od szczegółów implementacji adaptera. Jeśli w przyszłości zmienimy adapter na bazujący na połączeniu HTTP, zamiast `IOException` moglibyśmy otrzymać np. `HttpTimeoutException`.
    Dzięki opakowywaniu ich w `DownloadException`, warstwa prezentacji zawsze obsługuje jeden, ten sam typ błędu, niezależnie od tego, co stało się w tle.
2.  **Czytelność biznesowa:**
    Wyjątek `DownloadException` w jasny sposób dokumentuje w kodzie, że błąd dotyczy konkretnie procesu pobierania z YouTube, a nie innych generycznych operacji wejścia/wyjścia (I/O) systemu operacyjnego.
