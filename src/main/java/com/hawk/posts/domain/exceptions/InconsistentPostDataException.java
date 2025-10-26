package com.hawk.posts.domain.exceptions;

public class InconsistentPostDataException extends RuntimeException {

    public InconsistentPostDataException(Long id) {
        super("Inconsistent data in DB for Post id= " + id);
    }

    public InconsistentPostDataException(String message) {
        super(message);
    }
}
