package com.hawk.posts.domain.cqrs.queries;

import java.time.OffsetDateTime;

public record GetPostListQuery(
                int page,
                int size,
                String sort,
                String order,
                OffsetDateTime from,
                OffsetDateTime to,
                Long minLikes,
                String title) {
}