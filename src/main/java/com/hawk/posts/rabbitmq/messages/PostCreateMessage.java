package com.hawk.posts.rabbitmq.messages;

import java.util.UUID;

public record PostCreateMessage(UUID requestId, String title, String content) {
}
