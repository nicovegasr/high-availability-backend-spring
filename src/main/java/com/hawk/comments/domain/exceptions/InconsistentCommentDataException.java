package com.hawk.comments.domain.exceptions;

/**
 * When we have the id we can make custom message but when we are searching
 * lists we need to specify a message to know what are the item that is failing
 */
public class InconsistentCommentDataException extends RuntimeException {

    public InconsistentCommentDataException(Long id) {
        super("Inconsistent data in DB for comment id= " + id);
    }

    public InconsistentCommentDataException(String message) {
        super(message);
    }
}