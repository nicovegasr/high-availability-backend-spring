package com.hawk.comments.domain.cqrs.commands;

import com.hawk.comments.controllers.requests.CreateCommentRequest;

public record CreateCommentCommand(CreateCommentRequest request) {
}
