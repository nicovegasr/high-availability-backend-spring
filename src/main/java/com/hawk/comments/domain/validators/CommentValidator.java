package com.hawk.comments.domain.validators;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.StringUtils;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.comments.domain.model.Comment;

public class CommentValidator {

    public static void validate(Comment comment) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(comment.getContent())) {
            errors.add("content: Should not be null or empty/blank");
        } else if (comment.getContent().length() > 1000) {
            errors.add("content: Should not exceed 1000 characters");
        }

        if (comment.getLastModifiedDate() == null) {
            errors.add("lasModifiedDate: Should not be null");
        }

        if (comment.getCreatedAt() == null) {
            errors.add("createdAt: Should not be null");
        }

        if (comment.getPostId() == null) {
            errors.add("postId: Should not be null");
        }

        if (!errors.isEmpty()) {
            String badFields = "{" + String.join(", ", errors) + "}";
            throw new CommentInvalidFormatDomainException(
                    "Invalid format in comment (id='" + comment.getId() + "')" + " creation at fields: " + badFields);
        }
    }
}