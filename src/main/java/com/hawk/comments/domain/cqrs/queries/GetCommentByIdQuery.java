package com.hawk.comments.domain.cqrs.queries;

import io.micrometer.common.lang.NonNull;

public record GetCommentByIdQuery(
    @NonNull Long commentId
) { }