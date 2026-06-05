package com.youtube.downloader.domain.model;

public enum AudioFormat {
    MP3("mp3"),
    M4A("m4a"),
    WAV("wav"),
    FLAC("flac");

    private final String extension;

    AudioFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }

    @Override
    public String toString() {
        return extension;
    }
}