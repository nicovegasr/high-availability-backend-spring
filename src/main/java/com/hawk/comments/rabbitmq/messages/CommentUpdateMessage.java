package com.hawk.comments.rabbitmq.messages;

import java.util.UUID;

public record CommentUpdateMessage(UUID requestId, Long id, String content, Long postId) {
}
