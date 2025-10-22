package com.pjatk.musiclab.adapters.web.error;

import com.pjatk.musiclab.adapters.web.contract.ErrorDto;
import com.pjatk.musiclab.domain.exception.ArtistAlreadyExistsException;
import com.pjatk.musiclab.domain.exception.NameNotProvidedException;
import com.pjatk.musiclab.domain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ArtistAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handleArtistAlreadyExists(ArtistAlreadyExistsException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorDto("ARTIST_EXISTS", ex.getMessage()));
    }

    @ExceptionHandler(NameNotProvidedException.class)
    public ResponseEntity<ErrorDto> handleNameNotProvided(NameNotProvidedException ex){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorDto("NAME_NOT_PROVDED", ex.getMessage()));
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleIllegalArgument(IllegalArgumentException exception){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorDto("ILLEGAL_ARGMENT", exception.getMessage()));
    }
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorDto> handleNotFound(NotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorDto("NOT_FOUND", exception.getMessage()));
    }
}
