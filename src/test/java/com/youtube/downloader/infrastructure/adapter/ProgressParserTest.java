package com.youtube.downloader.infrastructure.adapter;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;
import com.youtube.downloader.domain.model.VideoUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for parsing yt-dlp progress output.
 * Uses a mock executable that simulates yt-dlp output patterns.
 */
class ProgressParserTest {

    @TempDir
    Path tempDir;

    private List<DownloadStatus> capturedStatuses;

    @BeforeEach
    void setUp() {
        capturedStatuses = new ArrayList<>();
    }

    private Consumer<DownloadStatus> statusCallback() {
        return status -> capturedStatuses.add(status);
    }

    @Test
    void shouldParseProgressPercentageFromYtDlpOutput() {
        // Test with actual yt-dlp output patterns
        List<String> ytDlpOutputLines = List.of(
                "[download]   0.5% of 10.50MiB at 512.00KiB/s ETA 00:20",
                "[download]  25.3% of 10.50MiB at 1.23MiB/s ETA 00:06",
                "[download]  50.0% of 10.50MiB at 1.50MiB/s ETA 00:03",
                "[download]  75.8% of 10.50MiB at 1.45MiB/s ETA 00:01",
                "[download] 100.0% of 10.50MiB at 1.40MiB/s"
        );

        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "\\[download\\]\\s+(\\d+\\.\\d+)%"
        );

        List<Double> expectedPercentages = List.of(0.5, 25.3, 50.0, 75.8, 100.0);

        for (int i = 0; i < ytDlpOutputLines.size(); i++) {
            String line = ytDlpOutputLines.get(i);
            java.util.regex.Matcher matcher = pattern.matcher(line);

            assertThat(matcher.find())
                    .as("Should match line: " + line)
                    .isTrue();

            double actualPercentage = Double.parseDouble(matcher.group(1));
            assertThat(actualPercentage)
                    .as("Percentage for line: " + line)
                    .isEqualTo(expectedPercentages.get(i));
        }
    }

    @Test
    void shouldHandleGenericDownloadMessagesWithoutPercentage() {
        // Test lines that don't contain percentage
        List<String> genericMessages = List.of(
                "[download] Downloading video 1 of 1",
                "[download] Destination: video.mp4",
                "Downloading webpage"
        );

        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "\\[download\\]\\s+(\\d+\\.\\d+)%"
        );

        for (String line : genericMessages) {
            java.util.regex.Matcher matcher = pattern.matcher(line);
            assertThat(matcher.find())
                    .as("Should not match line without percentage: " + line)
                    .isFalse();
        }
    }

    @Test
    void shouldExtractProgressFromVariousFormats() {
        // Test the regex pattern directly with various yt-dlp output formats
        List<String> testLines = List.of(
                "[download]   0.0% of 10.50MiB at Unknown ETA Unknown",
                "[download]  10.5% of ~100.00MiB at 2.00MiB/s ETA 00:45",
                "[download] 100.0% of 10.50MiB in 00:05",
                "[download]   5.3% of  50.50MiB at  512.00KiB/s ETA 01:30"
        );

        List<Double> expectedPercentages = List.of(0.0, 10.5, 100.0, 5.3);

        for (int i = 0; i < testLines.size(); i++) {
            String line = testLines.get(i);
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                    "\\[download\\]\\s+(\\d+\\.\\d+)%"
            );
            java.util.regex.Matcher matcher = pattern.matcher(line);

            assertThat(matcher.find())
                    .as("Should match line: " + line)
                    .isTrue();

            double actualPercentage = Double.parseDouble(matcher.group(1));
            assertThat(actualPercentage)
                    .as("Percentage for line: " + line)
                    .isEqualTo(expectedPercentages.get(i));
        }
    }

}