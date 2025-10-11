package com.pjatk.musiclab.domain.exception;

public class ArtistAlreadyExistsException extends RuntimeException{
    public ArtistAlreadyExistsException(String message){
        super(message);
    }
}
