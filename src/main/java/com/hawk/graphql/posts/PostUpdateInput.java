package com.hawk.graphql.posts;

/**
 * GraphQL input for updating an existing post.
 */
public record PostUpdateInput(Long id, String title, String content, Integer likes) {
}
