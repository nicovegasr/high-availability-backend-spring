package com.hawk.posts.domain.cqrs.queries;

import org.springframework.data.domain.Page;

import com.hawk.posts.domain.model.Post;

public interface PostQueryHandler {
    Post handle(GetPostByIdQuery query);

    Page<Post> handle(GetPostListQuery query);
    
}