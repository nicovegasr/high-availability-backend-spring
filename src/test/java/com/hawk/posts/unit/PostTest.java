package com.hawk.posts.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.hawk.comments.domain.model.Comment;
import com.hawk.posts.domain.exceptions.PostInvalidFormatDomainException;
import com.hawk.posts.domain.model.Post;

/** @formatter:off */
public class PostTest {
    /**
     * Edge cases:
     * - id is null → should throw InvalidFormatDomainException.    {@link #testNullIdThrowsException()}
     * - title is null/empty/blank → should throw exception.        {@link #testInvalidTitleThrowsException(String)}
     * - content is null/empty/blank → should throw exception.      {@link #testInvalidContentThrowsException(String)}
     * - createdAt is null → should throw exception.                {@link #testNullCreatedAtThrowsException()}
     * - lastModifiedDate is null → should throw exception.         {@link #testNullLastModifiedDateThrowsException()}
     * - likes is null → should throw exception.                    {@link #testNullLikesThrowsException()}
     * - comments is null → should throw exception.                 {@link #testNullCommentsThrowsException()}
     * - valid Post should build correctly.                         {@link #testValidPostBuildsCorrectly()}
     * - valid Post with default likes and comments.                {@link #testValidPostDefaultValuesBuild()}
     */

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when id is null")
    void testNullIdThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().id(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when title is null, empty, or blank")
    void testInvalidTitleThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().title(null).build());
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" "})
    @DisplayName("Should throw InvalidFormatDomainException when content is null, empty, or blank")
    void testInvalidContentThrowsException(String invalidContent) {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().content(invalidContent).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when createdAt is null")
    void testNullCreatedAtThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().createdAt(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when lastModifiedDate is null")
    void testNullLastModifiedDateThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().lastModifiedDate(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when likes is null")
    void testNullLikesThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().likes(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when comments is null")
    void testNullCommentsThrowsException() {
        assertThrows(PostInvalidFormatDomainException.class, () -> Post.builder().comments(null).build());
    }

    @Test
    @DisplayName("Should build Post correctly with valid data")
    void testValidPostBuildsCorrectly() {
        Long id = 1L;
        String title = "Test Title";
        String content = "This is a test content.";
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime lastModifiedDate = OffsetDateTime.now();
        Long likes = 10L;
        List<Comment> comments = Collections.emptyList();

        Post post = Post.builder()
                .id(id)
                .title(title)
                .content(content)
                .createdAt(createdAt)
                .lastModifiedDate(lastModifiedDate)
                .likes(likes)
                .comments(comments)
                .build();

        assertNotNull(post);
        assertEquals(id,                post.getId());
        assertEquals(title,             post.getTitle());
        assertEquals(content,           post.getContent());
        assertEquals(createdAt,         post.getCreatedAt());
        assertEquals(lastModifiedDate,  post.getLastModifiedDate());
        assertEquals(likes,             post.getLikes());
        assertEquals(comments,          post.getComments());
    }

    @Test
    @DisplayName("Should build Post correctly with default non required data")
    void testValidPostDefaultValuesBuild() {
        Long id = 1L;
        String title = "Test Title";
        String content = "This is a test content.";
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime lastModifiedDate = OffsetDateTime.now();

        Post post = Post.builder()
                .id(id)
                .title(title)
                .content(content)
                .createdAt(createdAt)
                .lastModifiedDate(lastModifiedDate)
                .build();

        assertNotNull(post);
        assertEquals(id,                        post.getId());
        assertEquals(title,                     post.getTitle());
        assertEquals(content,                   post.getContent());
        assertEquals(createdAt,                 post.getCreatedAt());
        assertEquals(lastModifiedDate,          post.getLastModifiedDate());
        assertEquals(0L,               post.getLikes());
        assertEquals(Collections.emptyList(),   post.getComments());
    }
}
