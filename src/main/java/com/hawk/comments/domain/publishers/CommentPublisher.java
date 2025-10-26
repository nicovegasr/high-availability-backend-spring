package com.hawk.comments.domain.publishers;

import java.util.UUID;

import com.hawk.comments.controllers.requests.CreateCommentRequest;
import com.hawk.comments.controllers.requests.DeleteCommentRequest;
import com.hawk.comments.controllers.requests.UpdateCommentRequest;

public interface CommentPublisher {
    UUID createComment(CreateCommentRequest request);

    UUID updateComment(UpdateCommentRequest request);

    UUID deleteComment(DeleteCommentRequest request);
}
