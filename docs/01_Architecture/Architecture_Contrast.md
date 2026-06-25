# Porównanie Podejść: Złe vs Dobre Projektowanie ⚖️

Aby w pełni docenić zalety czystej architektury i zasad SOLID zastosowanych w tym projekcie, warto porównać je z "naiwnym" podejściem monolitycznym, które często powstaje podczas szybkiego prototypowania.

---

## ❌ Naiwne Podejście (Jedna Wielka Klasa / Spagetti Code)

W podejściu naiwnym cała aplikacja mieści się w jednym pliku `Main.java`. Klasa ta jest odpowiedzialna za wszystko: parsowanie parametrów, walidację, budowanie poleceń systemowych, obsługę strumieni wejścia/wyjścia oraz wyświetlanie stanu na konsoli.

### Przykład takiego kodu (Antywzorzec):
```java
// ANTYWZORZEC - NIE STOSOWAĆ
public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Podaj URL!");
            return;
        }
        String url = args[0];
        // Brak walidacji typu - surowy String przekazywany bezpośrednio
        
        String outputDir = args.length > 1 ? args[1] : ".";
        File dir = new File(outputDir);
        if (!dir.exists() || !dir.isDirectory()) { // Zmieszana walidacja z logiką systemu
            System.err.println("Błędny katalog!");
            System.exit(1);
        }

        try {
            // Bezpośrednia zależność od Runtime.getRuntime().exec i konkretnego narzędzia yt-dlp
            Process process = Runtime.getRuntime().exec("yt-dlp -o " + outputDir + "/%(title)s.%(ext)s " + url);
            
            // Czytanie synchroniczne (ryzyko deadlocka na długich filmach!)
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("%")) {
                    // Skomplikowane parsowanie wklejone bezpośrednio w główną pętlę
                    System.out.print("\rPobieranie: " + line); 
                }
            }
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("\nSukces!");
            } else {
                System.out.println("\nBłąd!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

### 🔴 Dlaczego to podejście jest złe?
1.  **Złamanie zasady Single Responsibility Principle (SRP):** Klasa `Main` ma co najmniej 5 powodów do modyfikacji (zmiana biblioteki CLI, zmiana narzędzia pobierającego, zmiana formatu paska postępu, zmiana walidacji ścieżek, zmiana obsługi błędów).
2.  **Brak możliwości testowania jednostkowego (Zero Testability):** Nie da się przetestować walidacji katalogów bez jednoczesnego uruchamiania fizycznego procesu `yt-dlp`. Każdy test wymagałby połączenia z internetem i zainstalowanego programu w systemie operacyjnym.
3.  **Wysokie ryzyko zakleszczenia (Deadlock):** Brak wielowątkowej obsługi strumieni stdout/stderr doprowadzi do zawieszenia procesu przy pobieraniu większych plików.
4.  **Sztywne powiązanie (Tight Coupling):** Jeśli zechcesz przenieść tę logikę do aplikacji GUI lub serwisu webowego, musisz przepisać cały plik, ponieważ wypisywanie na konsolę (`System.out.print`) jest na sztywno splecione z pobieraniem procesu.

---

##  Modularne Podejście (Zastosowana Architektura Heksagonalna)

W naszym projekcie kod został podzielony na wyspecjalizowane komponenty o jasnych granicach odpowiedzialności.

| Cecha | Naiwne Podejście | Projekt Heksagonalny |
| :--- | :--- | :--- |
| **Zależność od narzędzia pobierającego** | Bezpośrednia w kodzie głównym | Ukryta za portem `VideoDownloaderPort` i wstrzykiwana dynamicznie |
| **Walidacja katalogów** | Wymieszana z logiką wejścia | W osobnym Use Case `DownloadVideoUseCase` |
| **Wizualizacja postępu** | Wplecione instrukcje `System.out.print` | Klasa `ConsoleUI` reagująca na abstrakcyjne eventy domenowe |
| **Testowalność** | Niemożliwa w izolacji | Pełna izolacja dzięki mockom portów i oddzieleniu parsera regex |
| **Rozbudowa (np. dodanie GUI)** | Wymaga przepisania i rozbicia kodu | Wystarczy napisać nowy moduł prezentacji, zachowując domenę i use case |

### 🟢 Dlaczego nasze podejście jest lepsze?
*   **Zasada Dependency Inversion (DIP):** Moduły wysokopoziomowe (biznesowe) nie zależą od modułów niskopoziomowych (narzędzi systemowych). Oba zależą od abstrakcji (portów).
*   **Bezpieczeństwo współbieżności:** Procesy systemowe są obsługiwane asynchronicznie, co zapobiega deadlockom i gwarantuje stabilność systemu.
*   **Czystość domenowa:** Klasy takie jak [[02_Source_Explanation/domain/model/VideoUrl|VideoUrl]] czy [[02_Source_Explanation/domain/model/DownloadStatus|DownloadStatus]] nie importują żadnych zewnętrznych bibliotek, dzięki czemu rdzeń systemu jest łatwy do zrozumienia i w 100% odporny na "starzenie się" bibliotek trzecich.
