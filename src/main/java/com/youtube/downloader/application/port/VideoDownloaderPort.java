package com.youtube.downloader.application.port;

import com.youtube.downloader.domain.model.DownloadRequest;
import com.youtube.downloader.domain.model.DownloadStatus;

import java.util.function.Consumer;

/**
 * Port interface for downloading videos.
 * This is the boundary between the application core and the infrastructure layer.
 * Implementations will use external tools like yt-dlp to perform actual downloads.
 */
public interface VideoDownloaderPort {

    /**
     * Downloads a video based on the provided request.
     *
     * @param request the download request containing URL, output directory, and format
     * @param statusCallback callback to report download progress and status updates
     * @throws DownloadException if the download fails
     */
    void download(DownloadRequest request, Consumer<DownloadStatus> statusCallback) throws DownloadException;
}