package com.jeeva.musicstreaming.storage.exception;

public class FileTooLargeException extends RuntimeException {

    public FileTooLargeException(long maxSizeInBytes) {
        super("Maximum allowed file size is "
                + (maxSizeInBytes / (1024 * 1024))
                + " MB.");
    }
}