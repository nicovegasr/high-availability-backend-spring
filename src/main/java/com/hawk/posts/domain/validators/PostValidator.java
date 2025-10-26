package com.hawk.posts.domain.validators;

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.StringUtils;

import com.hawk.posts.domain.exceptions.PostInvalidFormatDomainException;
import com.hawk.posts.domain.model.Post;

public class PostValidator {

    public static void validate(Post post) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(post.getContent())) {
            errors.add("content: Should not be null, empty or blank");
        } else if (post.getContent().length() > 5000) {
            errors.add("content: Should not exceed 5000 characters");
        }

        if (!StringUtils.hasText(post.getTitle())) {
            errors.add("title: Should not be null, empty or blank");
        } else if (post.getTitle().length() > 140) {
            errors.add("title: Should not exceed 140 characters");
        }

        if (post.getCreatedAt() == null) {
            errors.add("createdAt: Should not be null");
        }

        if (post.getLastModifiedDate() == null) {
            errors.add("lasModifiedDate: Should not be null");
        }

        if (post.getLikes() == null) {
            errors.add("likes: Should not be null");
        }

        if (post.getComments() == null) {
            errors.add("comments: Should not be null");
        }

        if (!errors.isEmpty()) {
            String badFields = "{" + String.join(", ", errors) + "}";
            throw new PostInvalidFormatDomainException(
                    "Invalid format in post(id='" + post.getId() + "')" + " creation at fields: " + badFields);
        }
    }
}