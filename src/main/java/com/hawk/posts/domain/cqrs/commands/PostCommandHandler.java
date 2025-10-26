package com.hawk.posts.domain.cqrs.commands;

import java.util.UUID;

public interface PostCommandHandler {
    UUID handle(CreatePostCommand command);

    UUID handle(UpdatePostCommand command);

    UUID handle(DeletePostCommand command);
}