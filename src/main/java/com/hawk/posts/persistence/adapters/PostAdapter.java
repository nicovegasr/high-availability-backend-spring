package com.hawk.posts.persistence.adapters;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.posts.domain.exceptions.InconsistentPostDataException;
import com.hawk.posts.domain.exceptions.PostInvalidFormatDomainException;
import com.hawk.posts.domain.exceptions.PostNotFoundException;
import com.hawk.posts.domain.model.Post;
import com.hawk.posts.domain.repositories.PostRepository;
import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.mapper.PostMapper;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PostAdapter implements PostRepository {

    private final PostMapper mapper;
    private final PostRepositoryJpa repository;

    @Override
    @Transactional(readOnly = true)
    public Post findById(Long postId) {
        Optional<PostEntity> post = repository.findById(postId);
        if (post.isEmpty()) {
            throw new PostNotFoundException(postId.toString());
        }
        try {
            return mapper.toDomain(post.get());
        } catch (PostInvalidFormatDomainException | CommentInvalidFormatDomainException e) {
            throw new InconsistentPostDataException(post.get().getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Post> getPosts(
            String sort,
            String order,
            OffsetDateTime from, OffsetDateTime to,
            Long minLikes,
            String title,
            int page,
            int size) {

        Specification<PostEntity> spec = Specification
                .allOf(
                        PostRepositoryJpa.Spec.withSorting(sort, order),
                        PostRepositoryJpa.Spec.createdBetween(from, to),
                        PostRepositoryJpa.Spec.minLikes(minLikes),
                        PostRepositoryJpa.Spec.titleContains(title));

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<PostEntity> entities = repository.findAll(spec, pageRequest);

        try {
            Page<Post> posts = entities.map(entity -> mapper.toDomain(entity));
            return posts;
        } catch (PostInvalidFormatDomainException | CommentInvalidFormatDomainException e) {
            throw new InconsistentPostDataException(e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Post> findAllById(List<Long> ids) {
        return repository.findAllById(ids).stream().map(post -> mapper.toDomain(post)).toList();
    }

    @Override
    @Transactional
    public void saveAll(List<Post> posts) {
        List<PostEntity> entities = posts.stream().map(post -> mapper.toEntity(post)).toList();
        repository.saveAll(entities);
    }

    @Override
    @Transactional
    public void deleteAllById(List<Long> ids) {
        repository.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void deleteAll() {
        repository.deleteAll();
    }

}
