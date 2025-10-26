package com.hawk.comments.persistence.mapper;

import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.persistence.entity.CommentEntity;

/**
 * Interface that should implement every CommentMapper, current implementations:
 *  - {@Link CommentMapstructMapper}: Mapper with Mapstruct.
 */
public interface CommentMapper {
    Comment toDomain(CommentEntity entity);

    CommentEntity toEntity(Comment domain);
}
