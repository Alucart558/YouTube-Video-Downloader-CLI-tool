package com.youtube.downloader.infrastructure.adapter;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.port.VideoDownloaderPort;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adapter that implements VideoDownloaderPort using the yt-dlp executable.
 * Follows Hexagonal Architecture - this is the concrete implementation that depends on external tool.
 */
public final class YtDlpAdapter implements VideoDownloaderPort {

    private static final Pattern PROGRESS_PATTERN = Pattern.compile(
            "\\[download\\]\\s+(\\d+\\.\\d+)%"
    );

    private final String ytDlpExecutablePath;

    public YtDlpAdapter(String ytDlpExecutablePath) {
        if (ytDlpExecutablePath == null || ytDlpExecutablePath.isBlank()) {
            throw new IllegalArgumentException("yt-dlp executable path cannot be null or blank");
        }
        this.ytDlpExecutablePath = ytDlpExecutablePath;
    }

    /**
     * Convenience constructor that assumes yt-dlp is on system PATH
     */
    public YtDlpAdapter() {
        this("yt-dlp");
    }

    @Override
    public void download(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException {
        Objects.requireNonNull(request, "Download request cannot be null");
        Objects.requireNonNull(statusCallback, "Status callback cannot be null");

        statusCallback.accept(DownloadStatus.started("Initializing download..."));

        List<String> command = buildCommand(request);

        try {
            executeDownload(command, statusCallback);
        } catch (IOException e) {
            throw new DownloadException("Failed to execute yt-dlp: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DownloadException("Download was interrupted", e);
        }
    }

    private List<String> buildCommand(DownloadRequest request) {
        List<String> command = new ArrayList<>();
        command.add(ytDlpExecutablePath);

        // Output directory
        command.add("-o");
        command.add(request.outputDirectory().resolve("%(title)s.%(ext)s").toString());

        // Audio extraction if requested
        if (request.isAudioOnly()) {
            command.add("-x"); // Extract audio
            command.add("--audio-format");
            command.add(request.audioFormat().orElseThrow().extension());
        }

        // Progress updates
        command.add("--newline"); // Force newline after each output line
        command.add("--no-playlist"); // Download single video only

        // Video URL
        command.add(request.videoUrl().value());

        return command;
    }

    private void executeDownload(List<String> command, Consumer<DownloadStatus> statusCallback)
            throws IOException, InterruptedException, DownloadException {

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(false); // Keep stdout and stderr separate

        Process process = processBuilder.start();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        try {
            // Read stdout asynchronously for progress updates
            executorService.submit(() -> readOutputStream(process, statusCallback));

            // Read stderr asynchronously for error messages
            List<String> errorLines = new ArrayList<>();
            executorService.submit(() -> readErrorStream(process, errorLines));

            // Wait for process to complete
            int exitCode = process.waitFor();

            // Shutdown executor and wait for stream readers to finish
            executorService.shutdown();
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }

            if (exitCode == 0) {
                statusCallback.accept(DownloadStatus.completed("Download completed successfully"));
            } else {
                String errorMessage = errorLines.isEmpty()
                    ? "yt-dlp exited with code " + exitCode
                    : String.join("\n", errorLines);
                throw new DownloadException("Download failed: " + errorMessage);
            }

        } finally {
            if (!executorService.isShutdown()) {
                executorService.shutdownNow();
            }
            process.destroy();
        }
    }

    private void readOutputStream(Process process, Consumer<DownloadStatus> statusCallback) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                parseProgressLine(line, statusCallback);
            }

        } catch (IOException e) {
            // Stream closed or process terminated - this is expected
        }
    }

    private void readErrorStream(Process process, List<String> errorLines) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (errorLines) {
                    errorLines.add(line);
                }
            }

        } catch (IOException e) {
            // Stream closed or process terminated - this is expected
        }
    }

    private void parseProgressLine(String line, Consumer<DownloadStatus> statusCallback) {
        if (line == null || line.isBlank()) {
            return;
        }

        Matcher matcher = PROGRESS_PATTERN.matcher(line);
        if (matcher.find()) {
            try {
                double progress = Double.parseDouble(matcher.group(1));
                statusCallback.accept(DownloadStatus.inProgress(progress, line.trim()));
            } catch (NumberFormatException e) {
                // Ignore malformed progress values
            }
        } else if (line.contains("[download]") || line.contains("Downloading")) {
            // Generic download message without percentage
            statusCallback.accept(DownloadStatus.inProgress(0.0, line.trim()));
        }
    }
}
