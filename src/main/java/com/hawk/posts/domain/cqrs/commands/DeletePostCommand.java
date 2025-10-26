package com.hawk.posts.domain.cqrs.commands;

import com.hawk.posts.controllers.requests.DeletePostRequest;

import lombok.NonNull;

public record DeletePostCommand(
        @NonNull DeletePostRequest deleteRequest

) {

}