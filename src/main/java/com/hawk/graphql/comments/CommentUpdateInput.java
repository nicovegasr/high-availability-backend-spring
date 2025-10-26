package com.hawk.graphql.comments;

/**
 * GraphQL input for updating a comment.
 */
public record CommentUpdateInput(Long id, String content, Long postId) {
}
