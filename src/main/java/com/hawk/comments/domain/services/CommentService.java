package com.hawk.comments.domain.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.hawk.comments.domain.cqrs.commands.CommentCommandHandler;
import com.hawk.comments.domain.cqrs.commands.CreateCommentCommand;
import com.hawk.comments.domain.cqrs.commands.DeleteCommentCommand;
import com.hawk.comments.domain.cqrs.commands.UpdateCommentCommand;
import com.hawk.comments.domain.cqrs.queries.CommentQueryHandler;
import com.hawk.comments.domain.cqrs.queries.GetAllCommentsQuery;
import com.hawk.comments.domain.cqrs.queries.GetCommentByIdQuery;
import com.hawk.comments.domain.model.Comment;
import com.hawk.comments.domain.publishers.CommentPublisher;
import com.hawk.comments.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService implements CommentQueryHandler, CommentCommandHandler {
    private final CommentRepository commentRepository;
    private final CommentPublisher commentPublisher;

    @Override
    public Comment handle(GetCommentByIdQuery query) {
        return commentRepository.getComentById(query.commentId());
    }

    @Override
    public Page<Comment> handle(GetAllCommentsQuery query) {
        return commentRepository.getAll(query.page(), query.size());
    }

    @Override
    public UUID handle(CreateCommentCommand command) {
        return commentPublisher.createComment(command.request());
    }

    @Override
    public UUID handle(UpdateCommentCommand command) {
        return commentPublisher.updateComment(command.request());
    }

    @Override
    public UUID handle(DeleteCommentCommand command) {
        return commentPublisher.deleteComment(command.request());
    }
}
