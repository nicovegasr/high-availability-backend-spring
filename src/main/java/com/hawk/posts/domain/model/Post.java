package com.hawk.posts.domain.model;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.hawk.comments.domain.model.Comment;
import com.hawk.posts.domain.validators.PostValidator;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class Post {

    private final Long id;

    private final String title;

    private final String content;

    @Builder.Default
    private final OffsetDateTime createdAt = OffsetDateTime.now();

    @Builder.Default
    private final OffsetDateTime lastModifiedDate = OffsetDateTime.now();

    @Builder.Default
    private final Long likes = 0L;

    @Builder.Default
    private final List<Comment> comments = Collections.emptyList();

    private Post(Long id,
            String title,
            String content,
            OffsetDateTime createdAt,
            OffsetDateTime lastModifiedDate,
            Long likes,
            List<Comment> comments) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.lastModifiedDate = lastModifiedDate;
        this.likes = likes;
        this.comments = comments;
        PostValidator.validate(this);
    }
}
