package com.hawk.posts.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating a post.
 */
// @formatter:off
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "UpdatePostRequest", description = "Payload to update a post asynchronously via batch endpoint")
public record UpdatePostRequest(
        @NotNull(message = "id must not be null") 
        @Schema(description = "ID of the post to update", example = "1") 
        Long id,

        @Size(max = 140, message = "title must be at most 140 characters") 
        @Schema(description = "New title for the post", example = "Updated title", maxLength = 140) 
        String title,

        @Size(max = 5000, message = "content must be at most 5000 characters") 
        @Schema(description = "New content for the post", example = "Updated content", maxLength = 5000) 
        String content,
        @Schema(description = "Updated likes count", example = "15") 
        Long likes
) {
}