package com.hawk.posts.persistence.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import com.hawk.comments.persistence.mapper.CommentMapstructMapper;
import com.hawk.posts.domain.model.Post;
import com.hawk.posts.persistence.entity.PostEntity;

@Mapper(componentModel = "spring", uses = CommentMapstructMapper.class, builder = @Builder(disableBuilder = false))
public interface PostMapstructMapper extends PostMapper {
    Post toDomain(PostEntity entity);

    PostEntity toEntity(Post domain);
}