package com.hawk.comments.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "CreateCommentRequest", description = "Payload to create a comment asynchronously")
public record CreateCommentRequest(
        @NotNull(message = "postId must not be null")
        @Schema(description = "Identifier of the post being commented", example = "1")
        Long postId,

        @NotBlank(message = "content must not be blank")
        @Size(max = 1000, message = "content must be at most 1000 characters")
        @Schema(description = "Comment body", example = "Great article!", maxLength = 1000)
        String content) {
}
