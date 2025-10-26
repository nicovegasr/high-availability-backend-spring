package com.hawk.comments.domain.exceptions;

public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException(String id) {
        super("Comment with id: '" + id + "' not found.");
    }
}
