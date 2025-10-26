package com.hawk.graphql.posts;

import java.time.OffsetDateTime;

import com.hawk.posts.domain.model.Post;

/**
 * GraphQL representation of a post.
 */
public record PostPayload(
        Long id,
        String title,
        String content,
        String createdAt,
        String lastModifiedDate,
        int likes) {

    public static PostPayload from(Post post) {
        return new PostPayload(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                toIso(post.getCreatedAt()),
                toIso(post.getLastModifiedDate()),
                toInt(post.getLikes()));
    }

    private static String toIso(OffsetDateTime value) {
        return value != null ? value.toString() : null;
    }

    private static int toInt(Long value) {
        return value == null ? 0 : Math.toIntExact(value);
    }
}
