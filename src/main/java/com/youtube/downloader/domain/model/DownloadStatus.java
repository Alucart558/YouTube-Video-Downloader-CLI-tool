package com.youtube.downloader.domain.model;

import java.util.Objects;
import java.util.Optional;

public final class DownloadStatus {
    private final State state;
    private final double progressPercentage;
    private final Optional<String> message;
    private final Optional<Throwable> error;

    private DownloadStatus(State state, double progressPercentage, Optional<String> message, Optional<Throwable> error) {
        this.state = state;
        this.progressPercentage = progressPercentage;
        this.message = message;
        this.error = error;
    }

    public static DownloadStatus inProgress(double progressPercentage, String message) {
        if (progressPercentage < 0.0 || progressPercentage > 100.0) {
            throw new IllegalArgumentException("Progress percentage must be between 0 and 100");
        }
        return new DownloadStatus(State.IN_PROGRESS, progressPercentage, Optional.ofNullable(message), Optional.empty());
    }

    public static DownloadStatus completed(String message) {
        return new DownloadStatus(State.COMPLETED, 100.0, Optional.ofNullable(message), Optional.empty());
    }

    public static DownloadStatus failed(Throwable error, String message) {
        return new DownloadStatus(State.FAILED, 0.0, Optional.ofNullable(message), Optional.ofNullable(error));
    }

    public static DownloadStatus started(String message) {
        return new DownloadStatus(State.STARTED, 0.0, Optional.ofNullable(message), Optional.empty());
    }

    public State state() {
        return state;
    }

    public double progressPercentage() {
        return progressPercentage;
    }

    public Optional<String> message() {
        return message;
    }

    public Optional<Throwable> error() {
        return error;
    }

    public boolean isCompleted() {
        return state == State.COMPLETED;
    }

    public boolean isFailed() {
        return state == State.FAILED;
    }

    public boolean isInProgress() {
        return state == State.IN_PROGRESS;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DownloadStatus that = (DownloadStatus) obj;
        return Double.compare(that.progressPercentage, progressPercentage) == 0 &&
                state == that.state &&
                Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(state, progressPercentage, message);
    }

    @Override
    public String toString() {
        return "DownloadStatus{" +
                "state=" + state +
                ", progressPercentage=" + progressPercentage +
                ", message=" + message +
                '}';
    }

    public enum State {
        STARTED,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }
}