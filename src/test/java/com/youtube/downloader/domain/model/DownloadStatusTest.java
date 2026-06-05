package com.youtube.downloader.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DownloadStatusTest {

    @Test
    void shouldCreateStartedStatus() {
        DownloadStatus status = DownloadStatus.started("Starting download");

        assertThat(status.state()).isEqualTo(DownloadStatus.State.STARTED);
        assertThat(status.progressPercentage()).isEqualTo(0.0);
        assertThat(status.message()).hasValue("Starting download");
        assertThat(status.error()).isEmpty();
    }

    @Test
    void shouldCreateInProgressStatus() {
        DownloadStatus status = DownloadStatus.inProgress(45.5, "Downloading...");

        assertThat(status.state()).isEqualTo(DownloadStatus.State.IN_PROGRESS);
        assertThat(status.progressPercentage()).isEqualTo(45.5);
        assertThat(status.message()).hasValue("Downloading...");
        assertThat(status.isInProgress()).isTrue();
    }

    @Test
    void shouldCreateCompletedStatus() {
        DownloadStatus status = DownloadStatus.completed("Download finished");

        assertThat(status.state()).isEqualTo(DownloadStatus.State.COMPLETED);
        assertThat(status.progressPercentage()).isEqualTo(100.0);
        assertThat(status.message()).hasValue("Download finished");
        assertThat(status.isCompleted()).isTrue();
    }

    @Test
    void shouldCreateFailedStatus() {
        Exception error = new RuntimeException("Network error");
        DownloadStatus status = DownloadStatus.failed(error, "Download failed");

        assertThat(status.state()).isEqualTo(DownloadStatus.State.FAILED);
        assertThat(status.progressPercentage()).isEqualTo(0.0);
        assertThat(status.message()).hasValue("Download failed");
        assertThat(status.error()).hasValue(error);
        assertThat(status.isFailed()).isTrue();
    }

    @Test
    void shouldRejectInvalidProgressPercentage() {
        assertThatThrownBy(() -> DownloadStatus.inProgress(-1.0, "Invalid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be between 0 and 100");

        assertThatThrownBy(() -> DownloadStatus.inProgress(101.0, "Invalid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be between 0 and 100");
    }

    @Test
    void shouldHandleNullMessage() {
        DownloadStatus status = DownloadStatus.started(null);

        assertThat(status.message()).isEmpty();
    }
}