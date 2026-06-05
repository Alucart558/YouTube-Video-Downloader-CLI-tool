package com.youtube.downloader.application.usecase;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.port.VideoDownloaderPort;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;
import com.youtube.downloader.domain.model.VideoUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DownloadVideoUseCaseTest {

    @Mock
    private VideoDownloaderPort videoDownloader;

    @Captor
    private ArgumentCaptor<DownloadRequest> requestCaptor;

    private List<DownloadStatus> capturedStatuses;

    private DownloadVideoUseCase useCase;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        useCase = new DownloadVideoUseCase(videoDownloader);
        capturedStatuses = new ArrayList<>();
    }

    private Consumer<DownloadStatus> statusCallback() {
        return status -> capturedStatuses.add(status);
    }

    @Test
    void shouldRejectNullVideoDownloaderPort() {
        assertThatThrownBy(() -> new DownloadVideoUseCase(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("VideoDownloaderPort cannot be null");
    }

    @Test
    void shouldExecuteVideoDownloadSuccessfully() throws Exception {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);

        doAnswer(invocation -> {
            Consumer<DownloadStatus> callback = invocation.getArgument(1);
            callback.accept(DownloadStatus.started("Starting..."));
            callback.accept(DownloadStatus.inProgress(50.0, "Downloading..."));
            callback.accept(DownloadStatus.completed("Done"));
            return null;
        }).when(videoDownloader).download(any(), any());

        useCase.execute(request, statusCallback());

        verify(videoDownloader).download(eq(request), any());
        assertThat(capturedStatuses).hasSize(3);
        assertThat(capturedStatuses.get(0).state()).isEqualTo(DownloadStatus.State.STARTED);
        assertThat(capturedStatuses.get(1).progressPercentage()).isEqualTo(50.0);
        assertThat(capturedStatuses.get(2).isCompleted()).isTrue();
    }

    @Test
    void shouldExecuteAudioDownloadSuccessfully() throws Exception {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.audioDownload(url, tempDir, AudioFormat.MP3);

        doAnswer(invocation -> {
            Consumer<DownloadStatus> callback = invocation.getArgument(1);
            callback.accept(DownloadStatus.started("Starting..."));
            callback.accept(DownloadStatus.completed("Done"));
            return null;
        }).when(videoDownloader).download(any(), any());

        useCase.execute(request, statusCallback());

        verify(videoDownloader).download(requestCaptor.capture(), any());
        DownloadRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.isAudioOnly()).isTrue();
        assertThat(capturedRequest.audioFormat()).hasValue(AudioFormat.MP3);
        assertThat(capturedStatuses).hasSize(2);
    }

    @Test
    void shouldRejectNullRequest() {
        assertThatThrownBy(() -> useCase.execute(null, statusCallback()))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Download request cannot be null");
    }

    @Test
    void shouldRejectNullStatusCallback() {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);

        assertThatThrownBy(() -> useCase.execute(request, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Status callback cannot be null");
    }

    @Test
    void shouldRejectNonExistentOutputDirectory() {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        Path nonExistentDir = tempDir.resolve("non-existent");
        DownloadRequest request = DownloadRequest.videoDownload(url, nonExistentDir);

        assertThatThrownBy(() -> useCase.execute(request, statusCallback()))
                .isInstanceOf(DownloadException.class)
                .hasMessageContaining("Output directory does not exist");
    }

    @Test
    void shouldRejectFileAsOutputDirectory() throws Exception {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        Path file = tempDir.resolve("file.txt");
        file.toFile().createNewFile();
        DownloadRequest request = DownloadRequest.videoDownload(url, file);

        assertThatThrownBy(() -> useCase.execute(request, statusCallback()))
                .isInstanceOf(DownloadException.class)
                .hasMessageContaining("Output path is not a directory");
    }

    @Test
    void shouldPropagateDownloadException() throws Exception {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");
        DownloadRequest request = DownloadRequest.videoDownload(url, tempDir);
        DownloadException exception = new DownloadException("Download failed");

        doAnswer(invocation -> {
            throw exception;
        }).when(videoDownloader).download(any(), any());

        assertThatThrownBy(() -> useCase.execute(request, statusCallback()))
                .isEqualTo(exception);
    }
}