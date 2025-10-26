package com.hawk.comments.rabbitmq.messages;

import java.util.UUID;

public record CommentDeleteMessage(UUID requestId, Long id) {
}
