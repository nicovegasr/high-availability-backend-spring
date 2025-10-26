package com.hawk.commons.maintenance;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/testing")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "challenge.features", name = "purge-enabled", havingValue = "true")
@Tag(name = "Testing Utilities", description = "Maintenance endpoints gated by feature flags")
public class TestingPurgeController {

    private final DataPurgeService dataPurgeService;

    @DeleteMapping("/posts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete all posts", description = "Purges every post (and cascade comments) for testing scenarios.")
    public void deleteAllPosts() {
        dataPurgeService.deleteAllPosts();
    }

    @DeleteMapping("/comments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete all comments", description = "Purges all comments without touching posts.")
    public void deleteAllComments() {
        dataPurgeService.deleteAllComments();
    }
}
