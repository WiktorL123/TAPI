package com.pjatk.musiclab.domain.exception;

import com.pjatk.musiclab.adapters.web.contract.ErrorDto;
import org.apache.coyote.Response;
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
}
