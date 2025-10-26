package com.hawk.posts.rabbitmq.messages;

import java.util.UUID;

public record PostDeleteMessage(UUID requestId, Long id) {
}