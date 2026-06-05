package com.youtube.downloader;

import com.youtube.downloader.application.usecase.DownloadVideoUseCase;
import com.youtube.downloader.infrastructure.adapter.YtDlpAdapter;
import com.youtube.downloader.presentation.cli.ConsoleUI;
import com.youtube.downloader.presentation.cli.DownloadCommand;
import picocli.CommandLine;

/**
 * Main entry point for the YouTube Video Downloader CLI.
 * Wires together all layers following Hexagonal Architecture.
 */
public final class Main {

    public static void main(String[] args) {
        // Infrastructure Layer - Adapter
        String ytDlpPath = detectYtDlpExecutable();
        YtDlpAdapter videoDownloader = new YtDlpAdapter(ytDlpPath);

        // Application Layer - Use Case
        DownloadVideoUseCase downloadVideoUseCase = new DownloadVideoUseCase(videoDownloader);

        // Presentation Layer - CLI
        ConsoleUI consoleUI = new ConsoleUI();
        DownloadCommand downloadCommand = new DownloadCommand(downloadVideoUseCase, consoleUI);

        // Execute
        CommandLine commandLine = new CommandLine(downloadCommand);
        int exitCode = commandLine.execute(args);
        System.exit(exitCode);
    }

    private static String detectYtDlpExecutable() {
        String customPath = System.getenv("YTDLP_PATH");
        if (customPath != null && !customPath.isBlank()) {
            return customPath;
        }

        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return isExecutableAvailable("yt-dlp.exe") ? "yt-dlp.exe" : "yt-dlp";
        }

        return "yt-dlp";
    }

    private static boolean isExecutableAvailable(String executable) {
        try {
            ProcessBuilder pb = new ProcessBuilder(executable, "--version");
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
}