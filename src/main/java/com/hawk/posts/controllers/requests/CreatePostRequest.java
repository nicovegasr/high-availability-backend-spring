package com.hawk.posts.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating posts in batch via REST controller.
 */
// @formatter:off
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "CreatePostRequest", description = "Payload to create a post asynchronously via REST endpoint")
public record CreatePostRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 140, message = "title must be at most 140 characters")
        @Schema(description = "Post title", example = "My first post", maxLength = 140)
        String title,

        @NotBlank(message = "content must not be blank")
        @Size(max = 5000, message = "content must be at most 5000 characters")
        @Schema(description = "Post content", example = "Hello, world!", maxLength = 5000)
        String content
) {
}