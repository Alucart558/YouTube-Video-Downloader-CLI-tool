package com.youtube.downloader.domain.model;

import java.util.Objects;

public final class VideoUrl {
    private final String url;

    private VideoUrl(String url) {
        this.url = url;
    }

    public static VideoUrl of(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Video URL cannot be null or blank");
        }
        if (!isValidUrl(url)) {
            throw new IllegalArgumentException("Invalid video URL format: " + url);
        }
        return new VideoUrl(url);
    }

    private static boolean isValidUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    public String value() {
        return url;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VideoUrl videoUrl = (VideoUrl) obj;
        return Objects.equals(url, videoUrl.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }

    @Override
    public String toString() {
        return "VideoUrl{" + url + '}';
    }
}