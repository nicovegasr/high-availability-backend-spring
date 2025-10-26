package com.hawk.posts.controllers.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for deleting a post.
 */
//@formatter:off
 @JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "DeletePostRequest", description = "Payload to delete a post asynchronously via batch endpoint")
//@formatter:off
public record DeletePostRequest(
        @NotNull(message = "id must not be null")
        @Schema(description = "ID of the post to delete", example = "1")
        Long id
) {
}