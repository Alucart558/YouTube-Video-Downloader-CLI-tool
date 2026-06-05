package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;

class ConsoleUITest {

    private StringWriter outBuffer;
    private StringWriter errBuffer;
    private ConsoleUI consoleUI;

    @BeforeEach
    void setUp() {
        outBuffer = new StringWriter();
        errBuffer = new StringWriter();
        PrintWriter out = new PrintWriter(outBuffer, true);
        PrintWriter err = new PrintWriter(errBuffer, true);
        consoleUI = new ConsoleUI(out, err, false); // Disable colors for easier testing
    }

    @Test
    void shouldDisplayStartForVideoDownload() {
        consoleUI.displayStart(
                "https://youtube.com/watch?v=test",
                "/downloads",
                null
        );

        String output = outBuffer.toString();
        assertThat(output).contains("Starting download");
        assertThat(output).contains("https://youtube.com/watch?v=test");
        assertThat(output).contains("/downloads");
        assertThat(output).contains("video");
    }

    @Test
    void shouldDisplayStartForAudioDownload() {
        consoleUI.displayStart(
                "https://youtube.com/watch?v=test",
                "/downloads",
                AudioFormat.MP3
        );

        String output = outBuffer.toString();
        assertThat(output).contains("Starting download");
        assertThat(output).contains("audio (mp3)");
    }

    @Test
    void shouldDisplayStartedStatus() {
        DownloadStatus status = DownloadStatus.started("Initializing...");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[STARTED]");
        assertThat(output).contains("Initializing...");
    }

    @Test
    void shouldDisplayInProgressStatus() {
        DownloadStatus status = DownloadStatus.inProgress(45.5, "Downloading...");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        // Accept both 45.5% and 45,5% for locale compatibility
        assertThat(output).containsAnyOf("45.5%", "45,5%");
        assertThat(output).contains("Downloading...");
        assertThat(output).contains("[");
        assertThat(output).contains("]");
    }

    @Test
    void shouldDisplayCompletedStatus() {
        DownloadStatus status = DownloadStatus.completed("Download finished");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[COMPLETED]");
        assertThat(output).contains("Download finished");
    }

    @Test
    void shouldDisplayFailedStatus() {
        DownloadStatus status = DownloadStatus.failed(new RuntimeException("Network error"), "Download failed");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[FAILED]");
        assertThat(output).contains("Network error");
    }

    @Test
    void shouldDisplaySuccess() {
        consoleUI.displaySuccess();

        String output = outBuffer.toString();
        assertThat(output).contains("completed successfully");
    }

    @Test
    void shouldDisplayError() {
        consoleUI.displayError("Something went wrong");

        String output = errBuffer.toString();
        assertThat(output).contains("Error");
        assertThat(output).contains("Something went wrong");
    }

    @Test
    void shouldBuildProgressBarForZeroPercent() {
        DownloadStatus status = DownloadStatus.inProgress(0.0, "Starting...");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[>");
    }

    @Test
    void shouldBuildProgressBarForFiftyPercent() {
        DownloadStatus status = DownloadStatus.inProgress(50.0, "Halfway...");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[=");
        assertThat(output).contains(">");
    }

    @Test
    void shouldBuildProgressBarForHundredPercent() {
        DownloadStatus status = DownloadStatus.inProgress(100.0, "Almost done...");

        consoleUI.displayStatus(status);

        String output = outBuffer.toString();
        assertThat(output).contains("[==============================]");
    }
}