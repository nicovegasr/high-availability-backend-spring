package com.hawk.posts.domain.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.hawk.posts.controllers.requests.CreatePostRequest;
import com.hawk.posts.controllers.requests.DeletePostRequest;
import com.hawk.posts.controllers.requests.UpdatePostRequest;
import com.hawk.posts.domain.cqrs.commands.CreatePostCommand;
import com.hawk.posts.domain.cqrs.commands.DeletePostCommand;
import com.hawk.posts.domain.cqrs.commands.PostCommandHandler;
import com.hawk.posts.domain.cqrs.commands.UpdatePostCommand;
import com.hawk.posts.domain.cqrs.queries.GetPostByIdQuery;
import com.hawk.posts.domain.cqrs.queries.GetPostListQuery;
import com.hawk.posts.domain.cqrs.queries.PostQueryHandler;
import com.hawk.posts.domain.model.Post;
import com.hawk.posts.domain.publishers.PostPublisher;
import com.hawk.posts.domain.repositories.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostService implements PostQueryHandler, PostCommandHandler {
    private final PostRepository postPort;
    private final PostPublisher publisher;

    /**
     * 
     * QUERIES SECTION
     * 
     */
    @Override
    public Post handle(GetPostByIdQuery query) {
        Post post = postPort.findById(query.postId());
        return post;
    }

    @Override
    public Page<Post> handle(GetPostListQuery query) {
        Page<Post> sortedPosts = postPort.getPosts(
                query.sort(),
                query.order(),
                query.from(),
                query.to(),
                query.minLikes(),
                query.title(),
                query.page(),
                query.size());

        return sortedPosts;
    }

    /**
     * 
     * COMMANDS SECTION
     * 
     */
    @Override
    public UUID handle(CreatePostCommand command) {
        CreatePostRequest createPostRequest = command.postRequest();
        return publisher.createPost(createPostRequest);
    }

    @Override
    public UUID handle(UpdatePostCommand command) {
        UpdatePostRequest putRequest = command.putRequest();
        return publisher.updatePost(putRequest);
    }

    @Override
    public UUID handle(DeletePostCommand command) {
        DeletePostRequest putRequest = command.deleteRequest();
        return publisher.deletePost(putRequest);
    }

}