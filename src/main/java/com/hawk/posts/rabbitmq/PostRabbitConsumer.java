package com.hawk.posts.rabbitmq;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.hawk.posts.domain.model.Post;
import com.hawk.posts.domain.repositories.PostRepository;
import com.hawk.posts.rabbitmq.messages.PostCreateMessage;
import com.hawk.posts.rabbitmq.messages.PostDeleteMessage;
import com.hawk.posts.rabbitmq.messages.PostUpdateMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Component
@RequiredArgsConstructor
@Log4j2
public class PostRabbitConsumer {

    private final PostRepository postRepository;

    @RabbitListener(queues = "${rabbit.posts.queues.create}", containerFactory = "batchFactory")
    public void onCreateBatch(List<PostCreateMessage> batch) {
        log.info("Received: '" + batch.size() + "'' creation request.");
        List<Post> posts = batch.parallelStream().map(request -> Post.builder()
                .content(request.content())
                .title(request.title())
                .build()).toList();
        postRepository.saveAll(posts);
    }

    @RabbitListener(queues = "${rabbit.posts.queues.update}", containerFactory = "batchFactory")
    public void onUpdateBatch(List<PostUpdateMessage> batch) {
        log.info("Received: '" + batch.size() + "' update request.");

        Map<Long, PostUpdateMessage> mapByPostId = batch.stream()
                .collect(Collectors.toMap(PostUpdateMessage::id, Function.identity(), (msg1, msg2) -> msg2));

        List<Post> posts = postRepository.findAllById(mapByPostId.keySet().stream().toList());

        List<Post> postsToUpdate = new ArrayList<>(posts.size());

        posts.stream().forEach(post -> {
            PostUpdateMessage message = mapByPostId.get(post.getId());
            String title = message.title() != null ? message.title() : post.getTitle();
            String content = message.content() != null ? message.content() : post.getContent();
            Long likes = message.likes() != null ? message.likes() : post.getLikes();

            Post posUpdated = post.toBuilder()
                    .title(title)
                    .content(content)
                    .likes(likes)
                    .lastModifiedDate(OffsetDateTime.now())
                    .build();

            postsToUpdate.add(posUpdated);

        });

        postRepository.saveAll(postsToUpdate);

    }

    @RabbitListener(queues = "${rabbit.posts.queues.delete}", containerFactory = "batchFactory")
    public void onDeleteBatch(List<PostDeleteMessage> batch) {
        log.info("Received: '" + batch.size() + "' delete request.");
        List<Long> ids = batch.stream()
                .map(PostDeleteMessage::id)
                .toList();
        postRepository.deleteAllById(ids);
    }

}