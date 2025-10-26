package com.hawk.graphql.comments;

import java.util.List;

import org.springframework.data.domain.Page;

import com.hawk.comments.domain.model.Comment;

/**
 * GraphQL page wrapper for comments.
 */
public record CommentPagePayload(
        List<CommentPayload> content,
        int page,
        int size,
        int totalElements,
        int totalPages,
        boolean last) {

    public static CommentPagePayload from(Page<Comment> page) {
        List<CommentPayload> payload = page.getContent().stream()
                .map(CommentPayload::from)
                .toList();

        return new CommentPagePayload(
                payload,
                page.getNumber(),
                page.getSize(),
                Math.toIntExact(page.getTotalElements()),
                page.getTotalPages(),
                page.isLast());
    }
}
