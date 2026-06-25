# Wyjaśnienie Kodu: domain/model/VideoUrl.java 🔗

Klasa `VideoUrl` reprezentuje domenowy obiekt wartości (Value Object) dla adresu URL filmu z serwisu YouTube. Zamiast operować na surowych napisach (`String`), co jest antywzorcem określanym jako *Primitive Obsession* (obsesja na punkcie prymitywów), opakowujemy go w dedykowany typ gwarantujący poprawność danych od momentu utworzenia.

---

## 📄 Kod źródłowy (`VideoUrl.java`)

```java
package com.youtube.downloader.domain.model;

import java.util.Objects;

public final class VideoUrl {
    private final String url;

    private VideoUrl(String url) {
        this.url = url;
    }

    public static VideoUrl of(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Video URL cannot be null or blank");
        }
        if (!isValidUrl(url)) {
            throw new IllegalArgumentException("Invalid video URL format: " + url);
        }
        return new VideoUrl(url);
    }

    private static boolean isValidUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    public String value() {
        return url;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VideoUrl videoUrl = (VideoUrl) obj;
        return Objects.equals(url, videoUrl.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }

    @Override
    public String toString() {
        return "VideoUrl{" + url + '}';
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 5:** Klasa jest oznaczona jako `public final`, co chroni jej strukturę przed dziedziczeniem i zapewnia niezmienność.
*   **Linia 6:** Prywatne, finalne pole `url` przechowujące surowy tekst adresu. Po zainicjalizowaniu w konstruktorze nie ma możliwości jego modyfikacji (brak setterów).
*   **Linie 8-10 (Konstruktor prywatny):** Standardowo, konstruktor jest zablokowany dla świata zewnętrznego. Obiekt może powstać wyłącznie za pomocą statycznej metody fabrykującej.
*   **Linie 12-20 (`of`):** Statyczna metoda wytwórcza. Pełni funkcję "strażnika poprawności" (validation guard):
    *   **Linie 13-15:** Sprawdzenie, czy URL nie jest nullem ani pustym napisem. Złamanie warunku rzuca `IllegalArgumentException`.
    *   **Linie 16-18:** Wywołanie wewnętrznej metody walidującej `isValidUrl`. Jeśli format jest nieprawidłowy, rzucany jest `IllegalArgumentException` z podaniem błędnego adresu.
    *   **Linia 19:** Gdy walidacja zakończy się sukcesem, konstruktor jest bezpiecznie wywoływany i zwracany jest poprawny obiekt `VideoUrl`.
*   **Linie 22-24 (`isValidUrl`):** Uproszczona walidacja formatu adresu. Na potrzeby projektu CLI weryfikowane jest jedynie to, czy adres zaczyna się od poprawnego protokołu sieciowego `http://` lub `https://`. Można w tym miejscu w przyszłości zaimplementować pełne wyrażenie regularne dla domen YouTube bez modyfikowania innych części kodu.
*   **Linie 26-28 (`value`):** Getter zwracający surowy adres String. Służy do przekazania parametru do adaptera `yt-dlp`.
*   **Linie 31-46 (Porównywanie i reprezentacja):** Nadpisanie metod `equals()` i `hashCode()`. Dwa obiekty `VideoUrl` są równe wtedy i tylko wtedy, gdy reprezentują dokładnie ten sam tekst adresu URL.
