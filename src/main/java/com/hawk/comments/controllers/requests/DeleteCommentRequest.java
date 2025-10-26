package com.hawk.comments.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "DeleteCommentRequest", description = "Payload to delete a comment asynchronously")
public record DeleteCommentRequest(
        @NotNull(message = "id must not be null")
        @Schema(description = "Comment identifier", example = "10")
        Long id) {
}
