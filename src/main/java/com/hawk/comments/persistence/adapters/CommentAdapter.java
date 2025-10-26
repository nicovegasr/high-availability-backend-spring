package com.hawk.comments.persistence.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.comments.domain.exceptions.CommentNotFoundException;
import com.hawk.comments.domain.exceptions.InconsistentCommentDataException;
import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.persistence.entity.CommentEntity;
import com.hawk.comments.persistence.mapper.CommentMapper;
import com.hawk.comments.persistence.repositories.CommentRepositoryJpa;
import com.hawk.comments.repositories.CommentRepository;
import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CommentAdapter implements CommentRepository {

    private final CommentRepositoryJpa commentRepositoryJpa;
    private final CommentMapper commentMapper;
    private final PostRepositoryJpa postRepositoryJpa;

    @Override
    @Transactional(readOnly = true)
    public Comment getComentById(Long commentId) {
        Optional<CommentEntity> comment = commentRepositoryJpa.findById(commentId);
        if (comment.isEmpty()) {
            throw new CommentNotFoundException(commentId.toString());
        }
        try {
            return commentMapper.toDomain(comment.get());
        } catch (CommentInvalidFormatDomainException e) {
            throw new InconsistentCommentDataException(comment.get().getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Comment> getAll(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<CommentEntity> entities = commentRepositoryJpa.findAll(pageRequest);
        return entities.map(entity -> {
            try {
                return commentMapper.toDomain(entity);
            } catch (CommentInvalidFormatDomainException e) {
                throw new InconsistentCommentDataException(entity.getId());
            }
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comment> findAllById(List<Long> ids) {
        return commentRepositoryJpa.findAllById(ids).stream().map(entity -> {
            try {
                return commentMapper.toDomain(entity);
            } catch (CommentInvalidFormatDomainException e) {
                throw new InconsistentCommentDataException(entity.getId());
            }
        }).toList();
    }

    @Override
    @Transactional
    public void saveAll(List<Comment> comments) {
        List<CommentEntity> entities = comments.stream().map(comment -> {
            CommentEntity entity = commentMapper.toEntity(comment);
            PostEntity postReference = postRepositoryJpa.getReferenceById(comment.getPostId());
            entity.setPost(postReference);
            return entity;
        }).toList();
        commentRepositoryJpa.saveAll(entities);
    }

    @Override
    @Transactional
    public void deleteAllById(List<Long> ids) {
        commentRepositoryJpa.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void deleteAll() {
        commentRepositoryJpa.deleteAll();
    }
}
