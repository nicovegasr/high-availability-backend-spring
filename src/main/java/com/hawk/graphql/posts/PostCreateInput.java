package com.hawk.graphql.posts;

/**
 * GraphQL input for creating a post.
 */
public record PostCreateInput(String title, String content) {
}
