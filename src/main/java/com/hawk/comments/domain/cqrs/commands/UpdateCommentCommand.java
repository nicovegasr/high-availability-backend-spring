package com.hawk.comments.domain.cqrs.commands;

import com.hawk.comments.controllers.requests.UpdateCommentRequest;

public record UpdateCommentCommand(UpdateCommentRequest request) {
}
