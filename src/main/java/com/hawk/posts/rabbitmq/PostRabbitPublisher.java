package com.hawk.posts.rabbitmq;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.hawk.posts.controllers.requests.CreatePostRequest;
import com.hawk.posts.controllers.requests.DeletePostRequest;
import com.hawk.posts.controllers.requests.UpdatePostRequest;
import com.hawk.posts.domain.publishers.PostPublisher;
import com.hawk.posts.rabbitmq.messages.PostCreateMessage;
import com.hawk.posts.rabbitmq.messages.PostDeleteMessage;
import com.hawk.posts.rabbitmq.messages.PostUpdateMessage;

@Component
public class PostRabbitPublisher implements PostPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String rkCreate;
    private final String rkUpdate;
    private final String rkDelete;
    private final String exchange;

    public PostRabbitPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbit.posts.exchange}") String exchange,
            @Value("${rabbit.posts.routing.create}") String rkCreate,
            @Value("${rabbit.posts.routing.update}") String rkUpdate,
            @Value("${rabbit.posts.routing.delete}") String rkDelete) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.rkCreate = rkCreate;
        this.rkUpdate = rkUpdate;
        this.rkDelete = rkDelete;
    }

    @Override
    public UUID createPost(CreatePostRequest request) {
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkCreate,
                new PostCreateMessage(requestId, request.title(), request.content()));
        return requestId;
    }

    @Override
    public UUID updatePost(UpdatePostRequest request) {
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkUpdate,
                new PostUpdateMessage(requestId, request.id(), request.title(),
                        request.content(), request.likes()));
        return requestId;
    }

    @Override
    public UUID deletePost(DeletePostRequest request) {
        Long id = request.id();
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkDelete,
                new PostDeleteMessage(requestId, id));
        return requestId;
    }
}
