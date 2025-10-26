package com.hawk.posts.persistence.mapper;

import com.hawk.posts.domain.model.Post;
import com.hawk.posts.persistence.entity.PostEntity;

/**
 * Interface that should implement every PostMapper, current implementations:
 *  - {@Link PostMapstructMapper}: Mapper with Mapstruct.
 */
public interface PostMapper {
    Post toDomain(PostEntity entity);

    PostEntity toEntity(Post domain);
}
