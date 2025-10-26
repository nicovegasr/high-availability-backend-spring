package com.hawk.posts.domain.repositories;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;

import com.hawk.posts.domain.model.Post;

public interface PostRepository {
    Post findById(Long postId);

    List<Post> findAllById(List<Long> postId);

    Page<Post> getPosts(
            String sort,
            String order,
            OffsetDateTime from, OffsetDateTime to,
            Long likes,
            String title,
            int page,
            int size);

    void saveAll(List<Post> posts);

    void deleteAllById(List<Long> ids);

    void deleteAll();
    
}
