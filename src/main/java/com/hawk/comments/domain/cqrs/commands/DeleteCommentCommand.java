package com.hawk.comments.domain.cqrs.commands;

import com.hawk.comments.controllers.requests.DeleteCommentRequest;

public record DeleteCommentCommand(DeleteCommentRequest request) {
}
