package com.hawk.posts.domain.exceptions;

public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(String id) {
        super("Post with id: '" + id + "' not found.");
    }
}
