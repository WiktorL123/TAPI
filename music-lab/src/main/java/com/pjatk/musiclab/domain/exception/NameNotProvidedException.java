package com.pjatk.musiclab.domain.exception;

public class NameNotProvidedException extends RuntimeException {
    public NameNotProvidedException(String message) {
        super(message);
    }
}
