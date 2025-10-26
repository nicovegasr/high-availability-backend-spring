package com.hawk.commons.handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.comments.domain.exceptions.CommentNotFoundException;
import com.hawk.comments.domain.exceptions.InconsistentCommentDataException;
import com.hawk.posts.domain.exceptions.InconsistentPostDataException;
import com.hawk.posts.domain.exceptions.PostInvalidFormatDomainException;
import com.hawk.posts.domain.exceptions.PostNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * All domain exceptions should return 400 BAD_REQUESTS.
     */
    @ExceptionHandler({
            PostInvalidFormatDomainException.class,
            CommentInvalidFormatDomainException.class
    })
    public ResponseEntity<String> handleInvalid(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    /**
     * All NotFound exceptions shoudl return 404 NOT FOUND.
     */
    @ExceptionHandler({
            PostNotFoundException.class,
            CommentNotFoundException.class
    })
    public ResponseEntity<String> handleNotFound(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    /**
     * Generic and inconsistent exceptions should return 500 INTERNAL SERVER ERROR.
     */
    @ExceptionHandler({
            Exception.class,
            InconsistentPostDataException.class,
            InconsistentCommentDataException.class
    })
    public ResponseEntity<String> handleGeneric(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Unexpected error: " + ex.getMessage());
    }
}