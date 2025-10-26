package com.hawk.comments.domain.cqrs.commands;

import java.util.UUID;

public interface CommentCommandHandler {
    UUID handle(CreateCommentCommand command);

    UUID handle(UpdateCommentCommand command);

    UUID handle(DeleteCommentCommand command);
}
