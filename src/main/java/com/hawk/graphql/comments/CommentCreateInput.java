package com.hawk.graphql.comments;

/**
 * GraphQL input for creating a comment.
 */
public record CommentCreateInput(Long postId, String content) {
}
