package com.youtube.downloader.application.usecase;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.port.VideoDownloaderPort;
import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Use case for downloading videos.
 * This orchestrates the download process by delegating to the VideoDownloaderPort.
 * Follows the Single Responsibility Principle - only coordinates the download flow.
 */
public class DownloadVideoUseCase {
    private final VideoDownloaderPort videoDownloader;

    public DownloadVideoUseCase(VideoDownloaderPort videoDownloader) {
        this.videoDownloader = Objects.requireNonNull(videoDownloader, "VideoDownloaderPort cannot be null");
    }

    /**
     * Executes the download operation.
     *
     * @param request the download request
     * @param statusCallback callback to receive status updates during download
     * @throws DownloadException if the download fails
     * @throws IllegalArgumentException if request is null
     */
    public void execute(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException {
        Objects.requireNonNull(request, "Download request cannot be null");
        Objects.requireNonNull(statusCallback, "Status callback cannot be null");

        validateRequest(request);
        videoDownloader.download(request, statusCallback);
    }

    private void validateRequest(DownloadRequest request) throws DownloadException {
        if (!request.outputDirectory().toFile().exists()) {
            throw new DownloadException("Output directory does not exist: " + request.outputDirectory());
        }

        if (!request.outputDirectory().toFile().isDirectory()) {
            throw new DownloadException("Output path is not a directory: " + request.outputDirectory());
        }

        if (!request.outputDirectory().toFile().canWrite()) {
            throw new DownloadException("Output directory is not writable: " + request.outputDirectory());
        }
    }
}