package com.youtube.downloader.domain.model;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class DownloadRequest {
    private final VideoUrl videoUrl;
    private final Path outputDirectory;
    private final Optional<AudioFormat> audioFormat;

    private DownloadRequest(VideoUrl videoUrl, Path outputDirectory, Optional<AudioFormat> audioFormat) {
        this.videoUrl = videoUrl;
        this.outputDirectory = outputDirectory;
        this.audioFormat = audioFormat;
    }

    public static DownloadRequest videoDownload(VideoUrl videoUrl, Path outputDirectory) {
        Objects.requireNonNull(videoUrl, "Video URL cannot be null");
        Objects.requireNonNull(outputDirectory, "Output directory cannot be null");
        return new DownloadRequest(videoUrl, outputDirectory, Optional.empty());
    }

    public static DownloadRequest audioDownload(VideoUrl videoUrl, Path outputDirectory, AudioFormat format) {
        Objects.requireNonNull(videoUrl, "Video URL cannot be null");
        Objects.requireNonNull(outputDirectory, "Output directory cannot be null");
        Objects.requireNonNull(format, "Audio format cannot be null");
        return new DownloadRequest(videoUrl, outputDirectory, Optional.of(format));
    }

    public VideoUrl videoUrl() {
        return videoUrl;
    }

    public Path outputDirectory() {
        return outputDirectory;
    }

    public Optional<AudioFormat> audioFormat() {
        return audioFormat;
    }

    public boolean isAudioOnly() {
        return audioFormat.isPresent();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DownloadRequest that = (DownloadRequest) obj;
        return Objects.equals(videoUrl, that.videoUrl) &&
                Objects.equals(outputDirectory, that.outputDirectory) &&
                Objects.equals(audioFormat, that.audioFormat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(videoUrl, outputDirectory, audioFormat);
    }

    @Override
    public String toString() {
        return "DownloadRequest{" +
                "videoUrl=" + videoUrl +
                ", outputDirectory=" + outputDirectory +
                ", audioFormat=" + audioFormat +
                '}';
    }
}