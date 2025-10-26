package com.hawk.comments.rabbitmq.messages;

import java.util.UUID;

public record CommentCreateMessage(UUID requestId, Long postId, String content) {
}
