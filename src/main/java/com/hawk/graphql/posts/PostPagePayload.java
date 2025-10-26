package com.hawk.graphql.posts;

import java.util.List;

import org.springframework.data.domain.Page;

import com.hawk.posts.domain.model.Post;

/**
 * GraphQL page wrapper for posts.
 */
public record PostPagePayload(
        List<PostPayload> content,
        int page,
        int size,
        int totalElements,
        int totalPages,
        boolean last) {

    public static PostPagePayload from(Page<Post> page) {
        List<PostPayload> payload = page.getContent().stream()
                .map(PostPayload::from)
                .toList();

        return new PostPagePayload(
                payload,
                page.getNumber(),
                page.getSize(),
                Math.toIntExact(page.getTotalElements()),
                page.getTotalPages(),
                page.isLast());
    }
}
