package com.hawk.comments.repositories;

import java.util.List;

import org.springframework.data.domain.Page;

import com.hawk.comments.domain.model.Comment;

public interface CommentRepository {
    Comment getComentById(Long commentId);

    Page<Comment> getAll(int page, int size);

    List<Comment> findAllById(List<Long> ids);

    void saveAll(List<Comment> comments);

    void deleteAllById(List<Long> ids);

    void deleteAll();
}
