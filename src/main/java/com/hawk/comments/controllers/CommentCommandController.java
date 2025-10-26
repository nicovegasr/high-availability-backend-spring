package com.hawk.comments.controllers;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hawk.comments.controllers.requests.CreateCommentRequest;
import com.hawk.comments.controllers.requests.DeleteCommentRequest;
import com.hawk.comments.controllers.requests.UpdateCommentRequest;
import com.hawk.comments.domain.cqrs.commands.CommentCommandHandler;
import com.hawk.comments.domain.cqrs.commands.CreateCommentCommand;
import com.hawk.comments.domain.cqrs.commands.DeleteCommentCommand;
import com.hawk.comments.domain.cqrs.commands.UpdateCommentCommand;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentCommandController {

    private final CommentCommandHandler commandHandler;

    @PostMapping
    @Operation(summary = "Create a comment asynchronously", description = "Enqueues a comment creation request")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> createComment(@Valid @RequestBody CreateCommentRequest body) {
        UUID requestId = commandHandler.handle(new CreateCommentCommand(body));
        return ResponseEntity.accepted().body(requestId);
    }

    @PutMapping
    @Operation(summary = "Update a comment asynchronously", description = "Enqueues a comment update request")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> updateComment(@Valid @RequestBody UpdateCommentRequest body) {
        UUID requestId = commandHandler.handle(new UpdateCommentCommand(body));
        return ResponseEntity.accepted().body(requestId);
    }

    @DeleteMapping
    @Operation(summary = "Delete a comment asynchronously", description = "Enqueues a comment deletion request")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Request accepted and enqueued"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<UUID> deleteComment(@Valid @RequestBody DeleteCommentRequest body) {
        UUID requestId = commandHandler.handle(new DeleteCommentCommand(body));
        return ResponseEntity.accepted().body(requestId);
    }
}
