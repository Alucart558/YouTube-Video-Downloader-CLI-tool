package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.usecase.DownloadVideoUseCase;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.VideoUrl;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.Callable;

/**
 * Picocli command for downloading YouTube videos.
 * Follows Hexagonal Architecture - this is the presentation layer adapter.
 */
@Command(
        name = "download",
        description = "Download a YouTube video or extract audio",
        mixinStandardHelpOptions = true,
        version = "1.0.0"
)
public final class DownloadCommand implements Callable<Integer> {

    @Parameters(
            index = "0",
            description = "YouTube video URL to download",
            paramLabel = "URL"
    )
    private String url;

    @Option(
            names = {"-o", "--output"},
            description = "Output directory (default: current directory)",
            defaultValue = "."
    )
    private String outputDirectory;

    @Option(
            names = {"-a", "--audio"},
            description = "Extract audio only. Valid formats: ${COMPLETION-CANDIDATES}",
            paramLabel = "FORMAT"
    )
    private AudioFormat audioFormat;

    private final DownloadVideoUseCase downloadVideoUseCase;
    private final ConsoleUI consoleUI;

    public DownloadCommand(DownloadVideoUseCase downloadVideoUseCase, ConsoleUI consoleUI) {
        this.downloadVideoUseCase = Objects.requireNonNull(downloadVideoUseCase, "Use case cannot be null");
        this.consoleUI = Objects.requireNonNull(consoleUI, "Console UI cannot be null");
    }

    @Override
    public Integer call() {
        try {
            VideoUrl videoUrl = VideoUrl.of(url);
            Path outputPath = Paths.get(outputDirectory).toAbsolutePath().normalize();

            DownloadRequest request = audioFormat == null
                    ? DownloadRequest.videoDownload(videoUrl, outputPath)
                    : DownloadRequest.audioDownload(videoUrl, outputPath, audioFormat);

            consoleUI.displayStart(videoUrl.value(), outputPath.toString(), audioFormat);

            downloadVideoUseCase.execute(request, status -> consoleUI.displayStatus(status));

            consoleUI.displaySuccess();
            return 0;

        } catch (IllegalArgumentException e) {
            consoleUI.displayError("Invalid input: " + e.getMessage());
            return 1;
        } catch (DownloadException e) {
            consoleUI.displayError("Download failed: " + e.getMessage());
            return 1;
        } catch (Exception e) {
            consoleUI.displayError("Unexpected error: " + e.getMessage());
            return 2;
        }
    }
}
