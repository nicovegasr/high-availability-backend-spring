package com.hawk.comments.rabbitmq;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.rabbitmq.messages.CommentCreateMessage;
import com.hawk.comments.rabbitmq.messages.CommentDeleteMessage;
import com.hawk.comments.rabbitmq.messages.CommentUpdateMessage;
import com.hawk.comments.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Component
@RequiredArgsConstructor
@Log4j2
public class CommentRabbitConsumer {

    private final CommentRepository commentRepository;

    @RabbitListener(queues = "${rabbit.comments.queues.create}", containerFactory = "batchFactory")
    public void onCreateBatch(List<CommentCreateMessage> batch) {
        log.info("Received '{}' comment creation requests.", batch.size());
        List<Comment> comments = batch.stream()
                .map(message -> Comment.builder()
                        .id(null)
                        .content(message.content())
                        .postId(message.postId())
                        .build())
                .toList();
        commentRepository.saveAll(comments);
    }

    @RabbitListener(queues = "${rabbit.comments.queues.update}", containerFactory = "batchFactory")
    public void onUpdateBatch(List<CommentUpdateMessage> batch) {
        log.info("Received '{}' comment update requests.", batch.size());

        Map<Long, CommentUpdateMessage> byId = batch.stream()
                .collect(Collectors.toMap(CommentUpdateMessage::id, Function.identity(), (a, b) -> b));

        List<Comment> persisted = commentRepository.findAllById(byId.keySet().stream().toList());
        List<Comment> toUpdate = new ArrayList<>(persisted.size());

        persisted.forEach(comment -> {
            CommentUpdateMessage message = byId.get(comment.getId());
            Comment updated = comment.toBuilder()
                    .content(message.content() != null ? message.content() : comment.getContent())
                    .postId(message.postId() != null ? message.postId() : comment.getPostId())
                    .lastModifiedDate(OffsetDateTime.now())
                    .build();
            toUpdate.add(updated);
        });

        commentRepository.saveAll(toUpdate);
    }

    @RabbitListener(queues = "${rabbit.comments.queues.delete}", containerFactory = "batchFactory")
    public void onDeleteBatch(List<CommentDeleteMessage> batch) {
        log.info("Received '{}' comment delete requests.", batch.size());
        List<Long> ids = batch.stream().map(CommentDeleteMessage::id).toList();
        commentRepository.deleteAllById(ids);
    }
}
