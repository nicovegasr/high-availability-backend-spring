package com.hawk.comments.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.persistence.entity.CommentEntity;
import com.hawk.comments.persistence.mapper.CommentMapper;
import com.hawk.comments.persistence.mapper.CommentMapstructMapper;
import com.hawk.posts.persistence.entity.PostEntity;

/** @formatter:off */
public class CommentMapperTest {

    /**
     * Cases:
     * - Map CommentEntity to Comment using mapstruct.    {@link #testEntityToDomainWithMapstruct()}
     * - Map Comment to CommentEntity using mapstruct.    {@link #testDomainToEntityWithMapstruct()}
     */

    private final CommentMapper mapStructMapper = Mappers.getMapper(CommentMapstructMapper.class);

    @Test
    @DisplayName("Should map CommentEntity to Comment correctly with mapstruct")
    void testEntityToDomainWithMapstruct() {
        CommentEntity entity = CommentEntity.builder()
                .id(1L)
                .content("Test Comment")
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .post(PostEntity.builder().id(99L).build())
                .build();

        Comment domain = mapStructMapper.toDomain(entity);

        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getContent(), domain.getContent());
        assertEquals(entity.getCreatedAt(), domain.getCreatedAt());
        assertEquals(entity.getLastModifiedDate(), domain.getLastModifiedDate());
        assertEquals(entity.getPost().getId(), domain.getPostId());
    }

    @Test
    @DisplayName("Should map Comment to CommentEntity correctly with mapstruct")
    void testDomainToEntityWithMapstruct() {
        Comment domain = Comment.builder()
                .id(1L)
                .content("Test Comment")
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .postId(99L)
                .build();

        CommentEntity entity = mapStructMapper.toEntity(domain);

        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getContent(), entity.getContent());
        assertEquals(domain.getCreatedAt(), entity.getCreatedAt());
        assertEquals(domain.getLastModifiedDate(), entity.getLastModifiedDate());
        assertNotNull(entity.getPost());
        assertEquals(domain.getPostId(), entity.getPost().getId());
    }
}
