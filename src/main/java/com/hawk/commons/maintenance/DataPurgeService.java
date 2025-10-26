package com.hawk.commons.maintenance;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hawk.comments.repositories.CommentRepository;
import com.hawk.posts.domain.repositories.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "challenge.features", name = "purge-enabled", havingValue = "true")
public class DataPurgeService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public void deleteAllPosts() {
        commentRepository.deleteAll();
        postRepository.deleteAll();
    }

    @Transactional
    public void deleteAllComments() {
        commentRepository.deleteAll();
    }
}
