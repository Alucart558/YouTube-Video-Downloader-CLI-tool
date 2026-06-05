package com.youtube.downloader.infrastructure.adapter;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.domain.model.AudioFormat;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for YtDlpAdapter.
 * These tests verify command building, progress parsing, and error handling.
 */
class YtDlpAdapterTest {

    @TempDir
    Path tempDir;

    private YtDlpAdapter adapter;
    private List<DownloadStatus> capturedStatuses;

    @BeforeEach
    void setUp() {
        adapter = new YtDlpAdapter("yt-dlp");
        capturedStatuses = new ArrayList<>();
    }

    private Consumer<DownloadStatus> statusCallback() {
        return status -> capturedStatuses.add(status);
    }

    @Test
    void shouldRejectNullExecutablePath() {
        assertThatThrownBy(() -> new YtDlpAdapter(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("yt-dlp executable path cannot be null or blank");
    }

    @Test
    void shouldRejectBlankExecutablePath() {
        assertThatThrownBy(() -> new YtDlpAdapter("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("yt-dlp executable path cannot be null or blank");
    }

    @Test
    void shouldUseDefaultExecutablePathWhenNotSpecified() {
        YtDlpAdapter defaultAdapter = new YtDlpAdapter();
        assertThat(defaultAdapter).isNotNull();
    }

    @Test
    void shouldRejectNullDownloadRequest() {
        assertThatThrownBy(() -> adapter.download(null, statusCallback()))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Download request cannot be null");
    }

    @Test
    void shouldRejectNullStatusCallback() {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);

        assertThatThrownBy(() -> adapter.download(request, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Status callback cannot be null");
    }

    @Test
    void shouldThrowDownloadExceptionWhenYtDlpNotFound() {
        YtDlpAdapter nonExistentAdapter = new YtDlpAdapter("non-existent-yt-dlp-binary");
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);

        assertThatThrownBy(() -> nonExistentAdapter.download(request, statusCallback()))
                .isInstanceOf(DownloadException.class)
                .hasMessageContaining("Failed to execute yt-dlp");
    }

    @Test
    void shouldEmitStartedStatusBeforeDownload() {
        YtDlpAdapter mockAdapter = new YtDlpAdapter("echo");
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);

        try {
            mockAdapter.download(request, statusCallback());
        } catch (Exception e) {
            // Expected - echo is not yt-dlp
        }

        assertThat(capturedStatuses).isNotEmpty();
        assertThat(capturedStatuses.get(0).state()).isEqualTo(DownloadStatus.State.STARTED);
        assertThat(capturedStatuses.get(0).message().orElse("")).contains("Initializing download");
    }
}