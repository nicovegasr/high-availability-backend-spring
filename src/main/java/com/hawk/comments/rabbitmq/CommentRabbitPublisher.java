package com.hawk.comments.rabbitmq;

import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.hawk.comments.controllers.requests.CreateCommentRequest;
import com.hawk.comments.controllers.requests.DeleteCommentRequest;
import com.hawk.comments.controllers.requests.UpdateCommentRequest;
import com.hawk.comments.domain.publishers.CommentPublisher;
import com.hawk.comments.rabbitmq.messages.CommentCreateMessage;
import com.hawk.comments.rabbitmq.messages.CommentDeleteMessage;
import com.hawk.comments.rabbitmq.messages.CommentUpdateMessage;

@Component
public class CommentRabbitPublisher implements CommentPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String rkCreate;
    private final String rkUpdate;
    private final String rkDelete;

    public CommentRabbitPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${rabbit.comments.exchange}") String exchange,
            @Value("${rabbit.comments.routing.create}") String rkCreate,
            @Value("${rabbit.comments.routing.update}") String rkUpdate,
            @Value("${rabbit.comments.routing.delete}") String rkDelete) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.rkCreate = rkCreate;
        this.rkUpdate = rkUpdate;
        this.rkDelete = rkDelete;
    }

    @Override
    public UUID createComment(CreateCommentRequest request) {
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkCreate,
                new CommentCreateMessage(requestId, request.postId(), request.content()));
        return requestId;
    }

    @Override
    public UUID updateComment(UpdateCommentRequest request) {
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkUpdate,
                new CommentUpdateMessage(requestId, request.id(), request.content(), request.postId()));
        return requestId;
    }

    @Override
    public UUID deleteComment(DeleteCommentRequest request) {
        UUID requestId = UUID.randomUUID();
        rabbitTemplate.convertAndSend(exchange, rkDelete,
                new CommentDeleteMessage(requestId, request.id()));
        return requestId;
    }
}
