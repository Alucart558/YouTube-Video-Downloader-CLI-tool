package com.youtube.downloader.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VideoUrlTest {

    @Test
    void shouldCreateValidHttpUrl() {
        VideoUrl url = VideoUrl.of("http://example.com/video");

        assertThat(url.value()).isEqualTo("http://example.com/video");
    }

    @Test
    void shouldCreateValidHttpsUrl() {
        VideoUrl url = VideoUrl.of("https://youtube.com/watch?v=test");

        assertThat(url.value()).isEqualTo("https://youtube.com/watch?v=test");
    }

    @Test
    void shouldRejectNullUrl() {
        assertThatThrownBy(() -> VideoUrl.of(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot be null or blank");
    }

    @Test
    void shouldRejectBlankUrl() {
        assertThatThrownBy(() -> VideoUrl.of("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot be null or blank");
    }

    @Test
    void shouldRejectInvalidUrlFormat() {
        assertThatThrownBy(() -> VideoUrl.of("not-a-url"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid video URL format");
    }

    @Test
    void shouldBeEqualWhenUrlsAreSame() {
        VideoUrl url1 = VideoUrl.of("https://youtube.com/video");
        VideoUrl url2 = VideoUrl.of("https://youtube.com/video");

        assertThat(url1).isEqualTo(url2);
        assertThat(url1.hashCode()).isEqualTo(url2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenUrlsDifferent() {
        VideoUrl url1 = VideoUrl.of("https://youtube.com/video1");
        VideoUrl url2 = VideoUrl.of("https://youtube.com/video2");

        assertThat(url1).isNotEqualTo(url2);
    }
}