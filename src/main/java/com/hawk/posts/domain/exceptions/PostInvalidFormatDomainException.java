package com.hawk.posts.domain.exceptions;

public class PostInvalidFormatDomainException extends RuntimeException {

    public PostInvalidFormatDomainException(String message) {
        super(message);
    }
}
