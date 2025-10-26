package com.hawk.comments.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.comments.domain.model.Comment;

/** @formatter:off */
public class CommentTest {
    /**
     * Edge cases:
     * - id is null → should throw InvalidFormatDomainException.    {@link #testNullIdThrowsException()}
     * - content is null/empty/blank → should throw exception.      {@link #testInvalidContentThrowsException(String)}
     * - createdAt is null → should throw exception.                {@link #testNullCreatedAtThrowsException()}
     * - lastModifiedDate is null → should throw exception.         {@link #testNullLastModifiedDateThrowsException()}
     * - postId is null → should throw exception.                   {@link #testNullPostIdThrowsException()}
     * - valid Comment should build correctly.                      {@link #testValidCommentBuildsCorrectly()}
     */

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when id is null")
    void testNullIdThrowsException() {
        assertThrows(CommentInvalidFormatDomainException.class, () -> Comment.builder().id(null).build());
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" "})
    @DisplayName("Should throw InvalidFormatDomainException when content is null, empty, or blank")
    void testInvalidContentThrowsException(String invalidContent) {
        assertThrows(CommentInvalidFormatDomainException.class, () -> Comment.builder().content(invalidContent).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when createdAt is null")
    void testNullCreatedAtThrowsException() {
        assertThrows(CommentInvalidFormatDomainException.class, () -> Comment.builder().createdAt(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when lastModifiedDate is null")
    void testNullLastModifiedDateThrowsException() {
        assertThrows(CommentInvalidFormatDomainException.class, () -> Comment.builder().lastModifiedDate(null).build());
    }

    @Test
    @DisplayName("Should throw InvalidFormatDomainException when postId is null")
    void testNullPostIdThrowsException() {
        assertThrows(CommentInvalidFormatDomainException.class, () -> Comment.builder().postId(null).build());
    }

    @Test
    @DisplayName("Should build Comment correctly with valid data")
    void testValidCommentBuildsCorrectly() {
        Long id = 1L;
        String content = "This is a test comment.";
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime lastModifiedDate = OffsetDateTime.now();
        Long postId = 2L;

        Comment comment = Comment.builder()
                .id(id)
                .content(content)
                .createdAt(createdAt)
                .lastModifiedDate(lastModifiedDate)
                .postId(postId)
                .build();

        assertNotNull(comment);
        assertEquals(id,                comment.getId());
        assertEquals(content,           comment.getContent());
        assertEquals(createdAt,         comment.getCreatedAt());
        assertEquals(lastModifiedDate,  comment.getLastModifiedDate());
        assertEquals(postId,            comment.getPostId());
    }
}
