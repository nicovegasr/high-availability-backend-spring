package com.hawk.posts.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.OffsetDateTime;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.hawk.posts.domain.model.Post;
import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.mapper.PostMapper;
import com.hawk.posts.persistence.mapper.PostMapstructMapper;

/** @formatter:off */
public class PostsMapperTest {
    /**
     *  Cases:
     *      - Map correctly from PostEntity hibernate to domain with Mapstruct.       {@link #testDomainToEntity()}
     *      - Map correctly from Post domain to hibernate with Mapstruct.            {@link #testEntityToDomain(String)}
    */
    private final PostMapper mapStructMapper = Mappers.getMapper(PostMapstructMapper.class);

    @Test
    @DisplayName("Should map PostEntity to Post correctly")
    void testEntityToDomain() {
        PostEntity entity = PostEntity.builder()
                .id(1L)
                .title("Test Title")
                .content("Test Content")
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .likes(5L)
                .comments(Collections.emptyList())
                .build();

        Post domain = mapStructMapper.toDomain(entity);

        assertEquals(entity.getId(), domain.getId());
        assertEquals(entity.getTitle(), domain.getTitle());
        assertEquals(entity.getContent(), domain.getContent());
        assertEquals(entity.getCreatedAt(), domain.getCreatedAt());
        assertEquals(entity.getLikes(), domain.getLikes());
        assertNotNull(domain.getComments());
    }

    @Test
    @DisplayName("Should map Post to PostEntity correctly")
    void testDomainToEntity() {
        Post domain = Post.builder()
                .id(1L)
                .title("Test Title")
                .content("Test Content")
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .likes(5L)
                .comments(Collections.emptyList())
                .build();

        PostEntity entity = mapStructMapper.toEntity(domain);

        assertEquals(domain.getId(), entity.getId());
        assertEquals(domain.getTitle(), entity.getTitle());
        assertEquals(domain.getContent(), entity.getContent());
        assertEquals(domain.getCreatedAt(), entity.getCreatedAt());
        assertEquals(domain.getLikes(), entity.getLikes());
        assertNotNull(entity.getComments());
    }
}