# YouTube Video Downloader CLI

A robust command-line tool for downloading YouTube videos and extracting audio, built with Java 21+ following Hexagonal Architecture (Ports and Adapters) and SOLID principles.

## Features

- ✅ Download YouTube videos in their original quality
- ✅ Extract audio in multiple formats (MP3, M4A, WAV, FLAC)
- ✅ Real-time progress display with visual progress bar
- ✅ Clean architecture with clear separation of concerns
- ✅ Comprehensive test coverage (31+ tests)
- ✅ Cross-platform support (Windows, macOS, Linux)

## Prerequisites

### Required
- **Java 21 or higher** - [Download JDK](https://adoptium.net/)
- **Maven 3.6+** - [Download Maven](https://maven.apache.org/download.cgi)
- **yt-dlp** - [Installation Guide](https://github.com/yt-dlp/yt-dlp#installation)

### Installing yt-dlp

**Windows (using winget):**
```bash
winget install yt-dlp
```

**macOS (using Homebrew):**
```bash
brew install yt-dlp
```

**Linux (using pip):**
```bash
pip install yt-dlp
```

**Verify installation:**
```bash
yt-dlp --version
```

## Build Instructions

### 1. Clone the repository
```bash
git clone <repository-url>
cd YouTube-Video-Downloader-CLI-tool
```

### 2. Build the project
```bash
mvn clean package
```

This creates an executable JAR with all dependencies:
- `target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar`

### 3. Run tests
```bash
mvn test
```

## Usage

### Basic Syntax
```bash
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar <URL> [OPTIONS]
```

### Download a Video
```bash
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ"
```

### Download to Specific Directory
```bash
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ" \
  -o ./downloads
```

### Extract Audio (MP3)
```bash
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ" \
  -o ./downloads \
  -a mp3
```

### Extract Audio (Other Formats)
```bash
# M4A format
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ" \
  -a m4a

# WAV format
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ" \
  -a wav

# FLAC format
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar \
  "https://youtube.com/watch?v=dQw4w9WgXcQ" \
  -a flac
```

### Command-Line Options

| Option | Description | Default |
|--------|-------------|---------|
| `<URL>` | YouTube video URL (required) | - |
| `-o, --output <DIR>` | Output directory | Current directory |
| `-a, --audio <FORMAT>` | Extract audio only (mp3, m4a, wav, flac) | None (download video) |
| `-h, --help` | Display help message | - |
| `-V, --version` | Display version | - |

## Configuration

### Custom yt-dlp Path
If yt-dlp is not in your system PATH, set the `YTDLP_PATH` environment variable:

**Windows:**
```cmd
set YTDLP_PATH=C:\path\to\yt-dlp.exe
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar <URL>
```

**Linux/macOS:**
```bash
export YTDLP_PATH=/path/to/yt-dlp
java -jar target/youtube-downloader-cli-1.0.0-jar-with-dependencies.jar <URL>
```

## Architecture

This project follows **Hexagonal Architecture (Ports and Adapters)** and **SOLID principles**:

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                     │
│  (CLI Commands, Console UI) - Picocli                   │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                  Application Layer                       │
│  (Use Cases, Port Interfaces) - Business Logic          │
└─────────────────┬───────────────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────────────┐
│                    Domain Layer                          │
│  (Value Objects, Entities) - Pure Business Models       │
└──────────────────────────────────────────────────────────┘
                  ▲
┌─────────────────┴───────────────────────────────────────┐
│                 Infrastructure Layer                     │
│  (YtDlpAdapter) - External Tool Integration             │
└──────────────────────────────────────────────────────────┘
```

### Layers

1. **Domain Layer** (`domain.model`)
   - Pure business logic with no external dependencies
   - Value objects: `VideoUrl`, `AudioFormat`, `DownloadRequest`, `DownloadStatus`

2. **Application Layer** (`application`)
   - Port interfaces: `VideoDownloaderPort`
   - Use cases: `DownloadVideoUseCase`
   - Domain exception: `DownloadException`

3. **Infrastructure Layer** (`infrastructure.adapter`)
   - `YtDlpAdapter` - Wraps yt-dlp executable using ProcessBuilder
   - Async stream reading for progress updates
   - Regex-based progress parsing

4. **Presentation Layer** (`presentation.cli`)
   - `DownloadCommand` - Picocli command handler
   - `ConsoleUI` - Console output with progress bar

## Project Structure

```
src/
├── main/java/com/youtube/downloader/
│   ├── Main.java                          # Entry point (Dependency Injection)
│   ├── domain/
│   │   └── model/
│   │       ├── VideoUrl.java              # Type-safe URL wrapper
│   │       ├── AudioFormat.java           # Supported audio formats
│   │       ├── DownloadRequest.java       # Download parameters
│   │       └── DownloadStatus.java        # Status updates
│   ├── application/
│   │   ├── port/
│   │   │   ├── VideoDownloaderPort.java   # Port interface
│   │   │   └── DownloadException.java     # Domain exception
│   │   └── usecase/
│   │       └── DownloadVideoUseCase.java  # Orchestrates download
│   ├── infrastructure/
│   │   └── adapter/
│   │       └── YtDlpAdapter.java          # yt-dlp wrapper
│   └── presentation/
│       └── cli/
│           ├── DownloadCommand.java       # CLI command
│           └── ConsoleUI.java             # Console UI
└── test/java/...                           # Mirror structure with tests
```

## Testing

The project includes comprehensive test coverage:

- **Domain Tests** (13 tests) - Value object validation
- **Application Tests** (8 tests) - Use case behavior
- **Infrastructure Tests** (10 tests) - Adapter integration and regex parsing
- **Presentation Tests** (11 tests) - CLI and UI behavior

Run all tests:
```bash
mvn test
```

Run with coverage report:
```bash
mvn clean test jacoco:report
```

## Troubleshooting

### "yt-dlp not found" error
- Ensure yt-dlp is installed and in your PATH
- Try setting `YTDLP_PATH` environment variable
- Verify with: `yt-dlp --version`

### Permission denied on output directory
- Ensure the output directory exists and is writable
- Check file system permissions

### Download fails with "Video unavailable"
- Verify the YouTube URL is correct
- Check if the video is region-restricted
- Update yt-dlp: `pip install --upgrade yt-dlp`

## Development

### Adding New Features
The hexagonal architecture makes it easy to extend:

1. **New download source?** Implement `VideoDownloaderPort` interface
2. **New output format?** Add to `AudioFormat` enum
3. **New CLI command?** Add new Picocli `@Command` class
4. **New validation?** Add to domain value objects

### Running in Development
```bash
mvn clean compile exec:java -Dexec.mainClass="com.youtube.downloader.Main" \
  -Dexec.args="https://youtube.com/watch?v=dQw4w9WgXcQ -o ./downloads"
```

## License

[Add your license here]

## Contributing

[Add contributing guidelines here]

## Acknowledgments

- Built with [yt-dlp](https://github.com/yt-dlp/yt-dlp)
- CLI powered by [Picocli](https://picocli.info/)