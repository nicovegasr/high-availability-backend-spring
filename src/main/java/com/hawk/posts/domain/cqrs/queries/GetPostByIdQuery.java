package com.hawk.posts.domain.cqrs.queries;

import io.micrometer.common.lang.NonNull;

public record GetPostByIdQuery(
    @NonNull Long postId
) { }