package com.hawk.posts.controllers;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hawk.posts.controllers.requests.CreatePostRequest;
import com.hawk.posts.controllers.requests.DeletePostRequest;
import com.hawk.posts.controllers.requests.UpdatePostRequest;
import com.hawk.posts.domain.cqrs.commands.CreatePostCommand;
import com.hawk.posts.domain.cqrs.commands.DeletePostCommand;
import com.hawk.posts.domain.cqrs.commands.PostCommandHandler;
import com.hawk.posts.domain.cqrs.commands.UpdatePostCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class CommandPostController {

    private final PostCommandHandler commandHandler;

    @PostMapping
    @Operation(summary = "Create a post asynchronously", description = "Enqueues a post creation request; processing is done in batch by the consumer")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> createPost(@Valid @RequestBody CreatePostRequest body) {
        UUID requestId = commandHandler.handle(new CreatePostCommand(body));

        return ResponseEntity.accepted().body(requestId);
    }

    @PutMapping
    @Operation(summary = "Update a post asynchronously", description = "Enqueues a post update request; processing is done in batch by the consumer")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> updatePost(@Valid @RequestBody UpdatePostRequest body) {
        UUID requestId = commandHandler.handle(new UpdatePostCommand(body));
        return ResponseEntity.accepted().body(requestId);
    }

    @DeleteMapping
    @Operation(summary = "Delete a post asynchronously", description = "Enqueues a post deletion request; processing is done in batch by the consumer")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> deletePost(@Valid @RequestBody DeletePostRequest body) {
        UUID requestId = commandHandler.handle(new DeletePostCommand(body));
        return ResponseEntity.accepted().body(requestId);
    }
}
