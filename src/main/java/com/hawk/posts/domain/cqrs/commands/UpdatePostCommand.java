package com.hawk.posts.domain.cqrs.commands;

import com.hawk.posts.controllers.requests.UpdatePostRequest;

import io.micrometer.common.lang.NonNull;

public record UpdatePostCommand(
        @NonNull UpdatePostRequest putRequest

) {

}