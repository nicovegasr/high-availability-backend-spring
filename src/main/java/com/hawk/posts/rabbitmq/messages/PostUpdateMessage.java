package com.hawk.posts.rabbitmq.messages;

import java.util.UUID;

public record PostUpdateMessage(UUID requestId, Long id, String title, String content, Long likes) {
}