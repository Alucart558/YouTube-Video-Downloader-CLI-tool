# Wyjaśnienie Maven: pom.xml 📦

Plik `pom.xml` (Project Object Model) to serce konfiguracji budowania projektu w narzędziu Maven. Definiuje on metadane projektu, wersję języka Java, zależności zewnętrzne oraz wtyczki sterujące cyklem budowania i testowania.

---

## 📄 Kod pliku `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.youtube.downloader</groupId>
    <artifactId>youtube-downloader-cli</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>YouTube Video Downloader CLI</name>
    <description>A CLI tool for downloading YouTube videos using yt-dlp</description>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <maven.compiler.release>21</maven.compiler.release>
        <picocli.version>4.7.5</picocli.version>
        <junit.version>5.10.2</junit.version>
        <assertj.version>3.25.3</assertj.version>
        <mockito.version>5.15.2</mockito.version>
    </properties>

    <dependencies>
        <!-- CLI framework -->
        <dependency>
            <groupId>info.picocli</groupId>
            <artifactId>picocli</artifactId>
            <version>${picocli.version}</version>
        </dependency>

        <!-- Testing dependencies -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.assertj</groupId>
            <artifactId>assertj-core</artifactId>
            <version>${assertj.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-junit-jupiter</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>net.bytebuddy</groupId>
            <artifactId>byte-buddy</artifactId>
            <version>1.15.11</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Compiler plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <release>21</release>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>info.picocli</groupId>
                            <artifactId>picocli-codegen</artifactId>
                            <version>${picocli.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>

            <!-- Surefire plugin for tests -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
                <configuration>
                    <argLine>
                        --add-opens java.base/java.lang=ALL-UNNAMED
                        --add-opens java.base/java.util=ALL-UNNAMED
                        -XX:+EnableDynamicAgentLoading
                    </argLine>
                </configuration>
            </plugin>

            <!-- Assembly plugin for fat JAR -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-assembly-plugin</artifactId>
                <version>3.7.1</version>
                <configuration>
                    <archive>
                        <manifest>
                            <mainClass>com.youtube.downloader.Main</mainClass>
                        </manifest>
                    </archive>
                    <descriptorRefs>
                        <descriptorRef>jar-with-dependencies</descriptorRef>
                    </descriptorRefs>
                </configuration>
                <executions>
                    <execution>
                        <id>make-assembly</id>
                        <phase>package</phase>
                        <goals>
                            <goal>single</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 🔍 Wyjaśnienie kluczowych sekcji

### 1. Właściwości projektu (Properties, Linie 16-25)
*   `maven.compiler.release`: Konfiguruje kompilator do używania nowoczesnej specyfikacji **Java 21**. Zapewnia to dostęp do rekordów, dopasowywania wzorców (pattern matching) i wirtualnych wątków.
*   Sekcja ta definiuje centralne zmienne wersji bibliotek, co ułatwia ich późniejszą aktualizację w jednym miejscu.

### 2. Zależności (Dependencies, Linie 27-66)
*   **`picocli`**: Główna zależność produkcyjna do obsługi interfejsu wiersza poleceń.
*   **`junit-jupiter`**: Silnik testowy JUnit 5. Z zakresem `<scope>test</scope>`, co oznacza, że biblioteka ta nie zostanie dołączona do wynikowego archiwum produkcyjnego JAR.
*   **`assertj-core`**: Biblioteka dostarczająca płynne asercje (fluent assertions), znacząco podnosząca czytelność kodu testowego.
*   **`mockito-core`** i **`mockito-junit-jupiter`**: Zestaw do mockowania (tworzenia atrap obiektów) z integracją z JUnit 5.
*   **`byte-buddy`**: Biblioteka manipulacji bajtkodem wykorzystywana przez Mockito. Jej wersja (1.15.11) wyznacza poziom kompatybilności z maszynami wirtualnymi Java (zobacz szczegóły problemu JDK 25 w [[00_Meta/BUGLOG|Buglog]]).

### 3. Wtyczki (Plugins, Linie 68-127)

#### a) `maven-compiler-plugin` (Linie 71-85)
Odpowiada za proces kompilacji kodu źródłowego. 
*   Konfiguracja `<annotationProcessorPaths>` włącza narzędzie `picocli-codegen` w czasie kompilacji. Picocli analizuje wtedy adnotacje w klasie [[02_Source_Explanation/presentation/cli/DownloadCommand|DownloadCommand]] i generuje pliki konfiguracyjne dla refleksji GraalVM, co ułatwia kompilację do obrazu natywnego oraz pozwala na weryfikację błędów w adnotacjach już na etapie kompilacji (a nie w czasie działania programu).

#### b) `maven-surefire-plugin` (Linie 88-99)
Odpowiada za uruchamianie testów jednostkowych.
*   Konfiguracja `<argLine>` dodaje parametry JVM otwierające pakiety `java.lang` i `java.util` dla nienazwanych modułów (`ALL-UNNAMED`). Oraz włącza dynamiczne ładowanie agentów (`-XX:+EnableDynamicAgentLoading`). Są to parametry niezbędne do prawidłowego funkcjonowania Mockito w środowiskach Java 21+.

#### c) `maven-assembly-plugin` (Linie 102-125)
Odpowiada za spakowanie skompilowanego projektu wraz ze wszystkimi jego bibliotekami zależnymi (np. Picocli) w jeden, samodzielny plik wykonywalny JAR, tzw. **Fat JAR** lub **JAR with dependencies**.
*   `<mainClass>` wskazuje na klasę startową [[02_Source_Explanation/Main|Main]], dzięki czemu użytkownik może uruchomić aplikację za pomocą prostego polecenia `java -jar plik.jar`, bez konieczności ręcznego definiowania classpath.
*   Plik wynikowy powstaje w folderze `target/` podczas wykonywania standardowej fazy budowania Maven: `mvn package`.
