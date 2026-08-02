package com.jeeva.musicstreaming.storage.exception;

public class EmptyFileException extends RuntimeException {

    public EmptyFileException() {
        super("Uploaded file is empty.");
    }
}