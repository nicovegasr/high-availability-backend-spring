package com.hawk.comments.persistence.mapper;

import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.persistence.entity.CommentEntity;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface CommentMapstructMapper extends CommentMapper {

    @Mapping(source = "post.id", target = "postId")
    Comment toDomain(CommentEntity entity);

    @Mapping(source = "postId", target = "post.id")
    CommentEntity toEntity(Comment domain);
}