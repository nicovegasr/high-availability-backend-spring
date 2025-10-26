package com.hawk.graphql.comments;

import java.time.OffsetDateTime;

import com.hawk.comments.domain.model.Comment;

/**
 * GraphQL representation of a comment.
 */
public record CommentPayload(
        Long id,
        String content,
        String createdAt,
        String lastModifiedDate,
        Long postId) {

    public static CommentPayload from(Comment comment) {
        return new CommentPayload(
                comment.getId(),
                comment.getContent(),
                toIso(comment.getCreatedAt()),
                toIso(comment.getLastModifiedDate()),
                comment.getPostId());
    }

    private static String toIso(OffsetDateTime value) {
        return value != null ? value.toString() : null;
    }
}
