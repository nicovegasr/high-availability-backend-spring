package com.hawk.comments.domain.model;

import java.time.OffsetDateTime;

import com.hawk.comments.domain.validators.CommentValidator;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class Comment {

    private final Long id;

    private final String content;

    @Builder.Default
    private final OffsetDateTime createdAt = OffsetDateTime.now();
    
    @Builder.Default
    private final OffsetDateTime lastModifiedDate = OffsetDateTime.now();

    private final Long postId;

    private Comment(Long id, String content, OffsetDateTime createdAt,
            OffsetDateTime lastModifiedDate, Long postId) {
        this.id = id;
        this.content = content;
        this.createdAt = createdAt;
        this.lastModifiedDate = lastModifiedDate;
        this.postId = postId;
        CommentValidator.validate(this);
    }
}