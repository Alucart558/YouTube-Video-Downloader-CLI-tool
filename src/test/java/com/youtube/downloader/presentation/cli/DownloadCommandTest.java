package com.youtube.downloader.presentation.cli;

import com.youtube.downloader.application.port.DownloadException;
import com.youtube.downloader.application.usecase.DownloadVideoUseCase;
import com.youtube.downloader.domain.model.AudioFormat;
import com.youtube.downloader.domain.model.DownloadStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import picocli.CommandLine;

import java.nio.file.Path;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DownloadCommandTest {

    @TempDir
    Path tempDir;

    @Mock
    private DownloadVideoUseCase downloadVideoUseCase;

    @Mock
    private ConsoleUI consoleUI;

    private DownloadCommand command;
    private CommandLine commandLine;

    @BeforeEach
    void setUp() {
        command = new DownloadCommand(downloadVideoUseCase, consoleUI);
        commandLine = new CommandLine(command);
    }

    @Test
    void shouldExecuteVideoDownloadSuccessfully() throws DownloadException {
        String[] args = {
                "https://youtube.com/watch?v=test123",
                "-o", tempDir.toString()
        };

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(0);
        verify(downloadVideoUseCase).execute(
                argThat(request ->
                        request.videoUrl().value().equals("https://youtube.com/watch?v=test123") &&
                                !request.isAudioOnly()
                ),
                any()
        );
        verify(consoleUI).displayStart(anyString(), anyString(), isNull());
        verify(consoleUI).displaySuccess();
    }

    @Test
    void shouldExecuteAudioDownloadSuccessfully() throws DownloadException {
        String[] args = {
                "https://youtube.com/watch?v=test123",
                "-o", tempDir.toString(),
                "-a", "mp3"
        };

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(0);
        verify(downloadVideoUseCase).execute(
                argThat(request ->
                        request.isAudioOnly() &&
                                request.audioFormat().isPresent() &&
                                request.audioFormat().get() == AudioFormat.MP3
                ),
                any()
        );
        verify(consoleUI).displayStart(anyString(), anyString(), eq(AudioFormat.MP3));
        verify(consoleUI).displaySuccess();
    }

    @Test
    void shouldUseCurrentDirectoryAsDefaultOutput() throws DownloadException {
        String[] args = {"https://youtube.com/watch?v=test123"};

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(0);
        verify(downloadVideoUseCase).execute(any(), any());
    }

    @Test
    void shouldHandleInvalidUrlWithExitCode1() throws DownloadException {
        String[] args = {"not-a-url", "-o", tempDir.toString()};

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(1);
        verify(consoleUI).displayError(contains("Invalid input"));
        verify(downloadVideoUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldHandleDownloadExceptionWithExitCode1() throws DownloadException {
        String[] args = {"https://youtube.com/watch?v=test123", "-o", tempDir.toString()};

        doThrow(new DownloadException("Network error"))
                .when(downloadVideoUseCase).execute(any(), any());

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(1);
        verify(consoleUI).displayError(contains("Download failed"));
    }

    @Test
    void shouldHandleUnexpectedExceptionWithExitCode2() throws DownloadException {
        String[] args = {"https://youtube.com/watch?v=test123", "-o", tempDir.toString()};

        doThrow(new RuntimeException("Unexpected error"))
                .when(downloadVideoUseCase).execute(any(), any());

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(2);
        verify(consoleUI).displayError(contains("Unexpected error"));
    }

    @Test
    void shouldPassStatusCallbackToUseCase() throws DownloadException {
        String[] args = {"https://youtube.com/watch?v=test123", "-o", tempDir.toString()};

        commandLine.execute(args);

        ArgumentCaptor<Consumer<DownloadStatus>> callbackCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(downloadVideoUseCase).execute(any(), callbackCaptor.capture());

        Consumer<DownloadStatus> callback = callbackCaptor.getValue();
        DownloadStatus testStatus = DownloadStatus.inProgress(50.0, "Test message");

        callback.accept(testStatus);

        verify(consoleUI).displayStatus(testStatus);
    }

    @Test
    void shouldDisplayHelpWhenRequestedWithExitCode0() throws DownloadException {
        String[] args = {"--help"};

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(0);
        verify(downloadVideoUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldDisplayVersionWhenRequestedWithExitCode0() throws DownloadException {
        String[] args = {"--version"};

        int exitCode = commandLine.execute(args);

        assertThat(exitCode).isEqualTo(0);
        verify(downloadVideoUseCase, never()).execute(any(), any());
    }

    private String contains(String substring) {
        return argThat((String arg) -> arg != null && arg.contains(substring));
    }
}