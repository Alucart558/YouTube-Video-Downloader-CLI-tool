package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.io.PrintWriter;

/**
 * Console UI component for displaying download progress and messages.
 * Handles all user-facing output in the CLI.
 */
public final class ConsoleUI {

    private static final String ANSI_RESET = "[0m";
    private static final String ANSI_GREEN = "[32m";
    private static final String ANSI_RED = "[31m";
    private static final String ANSI_YELLOW = "[33m";
    private static final String ANSI_BLUE = "[34m";

    private final PrintWriter out;
    private final PrintWriter err;
    private final boolean colorEnabled;

    public ConsoleUI(PrintWriter out, PrintWriter err, boolean colorEnabled) {
        this.out = out;
        this.err = err;
        this.colorEnabled = colorEnabled;
    }

    public ConsoleUI() {
        this(new PrintWriter(System.out, true), new PrintWriter(System.err, true), true);
    }

    public void displayStart(String url, String outputPath, AudioFormat audioFormat) {
        String mode = audioFormat == null ? "video" : "audio (" + audioFormat.extension() + ")";
        println(ANSI_BLUE, "Starting download...");
        println(ANSI_BLUE, "  URL: " + url);
        println(ANSI_BLUE, "  Output: " + outputPath);
        println(ANSI_BLUE, "  Mode: " + mode);
        out.println();
        out.flush();
    }

    public void displayStatus(DownloadStatus status) {
        switch (status.state()) {
            case STARTED -> println(ANSI_YELLOW, "[STARTED] " + status.message().orElse("Initializing..."));
            case IN_PROGRESS -> {
                String progressBar = buildProgressBar(status.progressPercentage());
                String message = status.message().orElse("");
                out.print("\r" + progressBar + " " + String.format("%.1f%%", status.progressPercentage()) + " - " + message);
                out.flush();
            }
            case COMPLETED -> {
                out.println();
                println(ANSI_GREEN, "[COMPLETED] " + status.message().orElse("Download finished"));
            }
            case FAILED -> {
                out.println();
                String errorMsg = status.error()
                        .map(Throwable::getMessage)
                        .or(status::message)
                        .orElse("Unknown error");
                println(ANSI_RED, "[FAILED] " + errorMsg);
            }
        }
    }

    public void displaySuccess() {
        out.println();
        println(ANSI_GREEN, "✓ Download completed successfully!");
        out.flush();
    }

    public void displayError(String message) {
        println(err, ANSI_RED, "✗ Error: " + message);
        err.flush();
    }

    private String buildProgressBar(double progress) {
        int totalBars = 30;
        int filledBars = (int) (progress / 100.0 * totalBars);
        StringBuilder bar = new StringBuilder("[");

        for (int i = 0; i < totalBars; i++) {
            if (i < filledBars) {
                bar.append("=");
            } else if (i == filledBars) {
                bar.append(">");
            } else {
                bar.append(" ");
            }
        }

        bar.append("]");
        return bar.toString();
    }

    private void println(String color, String message) {
        println(out, color, message);
    }

    private void println(PrintWriter writer, String color, String message) {
        if (colorEnabled) {
            writer.println(color + message + ANSI_RESET);
        } else {
            writer.println(message);
        }
    }
}