package com.hawk.comments.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hawk.comments.persistence.entity.CommentEntity;

public interface CommentRepositoryJpa extends JpaRepository<CommentEntity, Long> {

}
