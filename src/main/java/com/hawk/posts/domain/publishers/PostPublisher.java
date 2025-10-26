package com.hawk.posts.domain.publishers;

import java.util.UUID;

import com.hawk.posts.controllers.requests.CreatePostRequest;
import com.hawk.posts.controllers.requests.DeletePostRequest;
import com.hawk.posts.controllers.requests.UpdatePostRequest;

public interface PostPublisher {
    UUID createPost(CreatePostRequest request);

    UUID updatePost(UpdatePostRequest request);

    UUID deletePost(DeletePostRequest request);
}