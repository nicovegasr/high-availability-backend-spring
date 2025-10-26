package com.hawk.graphql.posts;

import java.util.Objects;

/**
 * GraphQL filter input for listing posts.
 */
public record PostFilterInput(
        Integer page,
        Integer size,
        PostSort sort,
        OrderDirection order,
        String from,
        String to,
        Integer minLikes,
        String title) {

    static final PostFilterInput DEFAULT = new PostFilterInput(null, null, null, null, null, null, null, null);

    int pageOrDefault() {
        return page != null ? page : 0;
    }

    int sizeOrDefault() {
        return size != null ? size : 100;
    }

    PostSort sortOrDefault() {
        return Objects.requireNonNullElse(sort, PostSort.CREATED_AT);
    }

    OrderDirection orderOrDefault() {
        return Objects.requireNonNullElse(order, OrderDirection.DESC);
    }

    Long minLikesAsLong() {
        return minLikes != null ? minLikes.longValue() : null;
    }
}
