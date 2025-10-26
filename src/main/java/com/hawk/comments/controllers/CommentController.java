package com.hawk.comments.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hawk.comments.domain.cqrs.queries.CommentQueryHandler;
import com.hawk.comments.domain.cqrs.queries.GetAllCommentsQuery;
import com.hawk.comments.domain.cqrs.queries.GetCommentByIdQuery;
import com.hawk.comments.domain.model.Comment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

// @formatter:off
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Endpoints for retrieving comments")
public class CommentController {

    private final CommentQueryHandler queryHandler;

    @GetMapping("/{id}")
    @Operation(summary = "Get a comment by id", description = "Returns the comment that matches the provided identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment found"),
            @ApiResponse(responseCode = "400", description = "Invalid comment format"),
            @ApiResponse(responseCode = "404", description = "Comment not found"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<Comment> getPostById(@PathVariable Long id) {
        Comment post = queryHandler.handle(new GetCommentByIdQuery(id));
        return ResponseEntity.ok(post);
    }

    @GetMapping
    @Operation(summary = "List comments", description = "Returns a paginated list of comments.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comments retrieved"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal error")
    })
    public ResponseEntity<Page<Comment>> getComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        Page<Comment> posts = queryHandler.handle(new GetAllCommentsQuery(page, size));
        return ResponseEntity.ok(posts);
    }

}
