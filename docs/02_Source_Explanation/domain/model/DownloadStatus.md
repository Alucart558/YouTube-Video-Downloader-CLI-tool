# Wyjaśnienie Kodu: domain/model/DownloadStatus.java 📊

Klasa `DownloadStatus` jest obiektem wartości (Value Object) reprezentującym stan i postęp operacji pobierania w danej chwili. Zawiera wbudowaną maszynę stanów (`State`) oraz logikę sprawdzania poprawności przejść.

---

## 📄 Kod źródłowy (`DownloadStatus.java`)

```java
package com.youtube.downloader.domain.model;

import java.util.Objects;
import java.util.Optional;

public final class DownloadStatus {
    private final State state;
    private final double progressPercentage;
    private final Optional<String> message;
    private final Optional<Throwable> error;

    private DownloadStatus(State state, double progressPercentage, Optional<String> message, Optional<Throwable> error) {
        this.state = state;
        this.progressPercentage = progressPercentage;
        this.message = message;
        this.error = error;
    }

    public static DownloadStatus inProgress(double progressPercentage, String message) {
        if (progressPercentage < 0.0 || progressPercentage > 100.0) {
            throw new IllegalArgumentException("Progress percentage must be between 0 and 100");
        }
        return new DownloadStatus(State.IN_PROGRESS, progressPercentage, Optional.ofNullable(message), Optional.empty());
    }

    public static DownloadStatus completed(String message) {
        return new DownloadStatus(State.COMPLETED, 100.0, Optional.ofNullable(message), Optional.empty());
    }

    public static DownloadStatus failed(Throwable error, String message) {
        return new DownloadStatus(State.FAILED, 0.0, Optional.ofNullable(message), Optional.ofNullable(error));
    }

    public static DownloadStatus started(String message) {
        return new DownloadStatus(State.STARTED, 0.0, Optional.ofNullable(message), Optional.empty());
    }

    public State state() {
        return state;
    }

    public double progressPercentage() {
        return progressPercentage;
    }

    public Optional<String> message() {
        return message;
    }

    public Optional<Throwable> error() {
        return error;
    }

    public boolean isCompleted() {
        return state == State.COMPLETED;
    }

    public boolean isFailed() {
        return state == State.FAILED;
    }

    public boolean isInProgress() {
        return state == State.IN_PROGRESS;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DownloadStatus that = (DownloadStatus) obj;
        return Double.compare(that.progressPercentage, progressPercentage) == 0 &&
                state == that.state &&
                Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(state, progressPercentage, message);
    }

    @Override
    public String toString() {
        return "DownloadStatus{" +
                "state=" + state +
                ", progressPercentage=" + progressPercentage +
                ", message=" + message +
                '}';
    }

    public enum State {
        STARTED,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }
}
```

---

## 🔍 Wyjaśnienie linijka po linijce

*   **Linia 7:** Definicja pól klasy jako finalnych. Obiekt statusu jest niezmienny (immutable) – każda aktualizacja postępu (np. z 10% do 11%) tworzy nowy obiekt `DownloadStatus`. Zapobiega to problemom z widocznością wątkową (Thread Safety).
*   **Linie 8-10 (Pola stanu):**
    *   `state` – aktualny krok zdefiniowany w enumie `State`.
    *   `progressPercentage` – wartość numeryczna typu `double` reprezentująca procent pobrania pliku.
    *   `message` – opcjonalny opis/log tekstowy przesyłany z zewnętrznego programu.
    *   `error` – opcjonalny obiekt wyjątku `Throwable` w razie niepowodzenia pobierania.
*   **Linie 12-17 (Prywatny konstruktor):** Inicjalizuje wszystkie pola stanu. Zabezpiecza przed bezpośrednim powołaniem obiektu poza metodami fabrycznymi.
*   **Linie 19-24 (`inProgress`):** Statyczna fabryka dla stanu w toku. Zawiera ważną biznesowo walidację – procent postępu musi mieścić się w przedziale $[0.0, 100.0]$. Złamanie tej zasady rzuca natychmiast `IllegalArgumentException`.
*   **Linie 26-28 (`completed`):** Tworzy status zakończenia. Automatycznie ustawia wartość procentową na sztywno na `100.0`.
*   **Linie 30-32 (`failed`):** Tworzy status błędu. Ustawia procent postępu na `0.0` oraz zapisuje przekazany obiekt wyjątku (np. błąd połączenia).
*   **Linie 34-36 (`started`):** Tworzy status początkowy. Ustawia procent na `0.0` oraz stan na `STARTED`.
*   **Linie 54-64 (Metody pomocnicze):** Funkcje `isCompleted()`, `isFailed()` oraz `isInProgress()` ułatwiają warstwie prezentacji i testom sprawdzanie stanów bez konieczności bezpośredniego porównywania obiektów enuma.
*   **Linie 90-95 (`State`):** Wewnętrzny enum definiujący 4 możliwe stany pobierania.
