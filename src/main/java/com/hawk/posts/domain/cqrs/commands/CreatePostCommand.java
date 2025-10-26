package com.hawk.posts.domain.cqrs.commands;

import com.hawk.posts.controllers.requests.CreatePostRequest;

import io.micrometer.common.lang.NonNull;

public record CreatePostCommand(
        @NonNull CreatePostRequest postRequest

) {

}