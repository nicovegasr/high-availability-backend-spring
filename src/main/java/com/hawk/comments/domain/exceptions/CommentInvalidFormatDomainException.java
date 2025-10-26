package com.hawk.comments.domain.exceptions;

public class CommentInvalidFormatDomainException extends RuntimeException {

    public CommentInvalidFormatDomainException(String message) {
        super(message);
    }
}
