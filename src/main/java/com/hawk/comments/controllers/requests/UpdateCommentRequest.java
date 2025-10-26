package com.hawk.comments.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "UpdateCommentRequest", description = "Payload to update a comment asynchronously")
public record UpdateCommentRequest(
        @NotNull(message = "id must not be null")
        @Schema(description = "Comment identifier", example = "10")
        Long id,

        @Size(max = 1000, message = "content must be at most 1000 characters")
        @Schema(description = "New content", example = "Updated comment body", maxLength = 1000)
        String content,

        @Schema(description = "Post identifier hosting the comment", example = "1")
        Long postId) {
}
