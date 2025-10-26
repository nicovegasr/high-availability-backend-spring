package com.hawk.graphql.posts;

/**
 * Sorting options supported for post listings.
 */
public enum PostSort {
    CREATED_AT("createdAt"),
    LIKES("likes");

    private final String property;

    PostSort(String property) {
        this.property = property;
    }

    public String property() {
        return property;
    }
}
