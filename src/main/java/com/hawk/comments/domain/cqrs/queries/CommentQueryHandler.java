package com.hawk.comments.domain.cqrs.queries;

import org.springframework.data.domain.Page;

import com.hawk.comments.domain.model.Comment;

public interface CommentQueryHandler {
    Comment handle(GetCommentByIdQuery query);

    Page<Comment> handle(GetAllCommentsQuery query);

}