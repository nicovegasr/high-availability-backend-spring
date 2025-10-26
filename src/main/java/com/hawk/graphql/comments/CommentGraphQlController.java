package com.hawk.graphql.comments;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.hawk.comments.controllers.requests.CreateCommentRequest;
import com.hawk.comments.controllers.requests.DeleteCommentRequest;
import com.hawk.comments.controllers.requests.UpdateCommentRequest;
import com.hawk.comments.domain.cqrs.commands.CommentCommandHandler;
import com.hawk.comments.domain.cqrs.commands.CreateCommentCommand;
import com.hawk.comments.domain.cqrs.commands.DeleteCommentCommand;
import com.hawk.comments.domain.cqrs.commands.UpdateCommentCommand;
import com.hawk.comments.domain.cqrs.queries.CommentQueryHandler;
import com.hawk.comments.domain.cqrs.queries.GetAllCommentsQuery;
import com.hawk.comments.domain.cqrs.queries.GetCommentByIdQuery;
import com.hawk.comments.domain.model.Comment;
import com.hawk.graphql.common.CommandResponsePayload;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CommentGraphQlController {

    private final CommentQueryHandler queryHandler;
    private final CommentCommandHandler commandHandler;

    @QueryMapping
    public CommentPayload comment(@Argument Long id) {
        Comment comment = queryHandler.handle(new GetCommentByIdQuery(id));
        return CommentPayload.from(comment);
    }

    @QueryMapping
    public CommentPagePayload comments(@Argument Integer page, @Argument Integer size) {
        int pageNumber = page != null ? page : 0;
        int pageSize = size != null ? size : 100;

        Page<Comment> results = queryHandler.handle(new GetAllCommentsQuery(pageNumber, pageSize));
        return CommentPagePayload.from(results);
    }

    @MutationMapping
    public CommandResponsePayload createComment(@Argument CommentCreateInput input) {
        CreateCommentRequest request = new CreateCommentRequest(input.postId(), input.content());
        UUID id = commandHandler.handle(new CreateCommentCommand(request));
        return CommandResponsePayload.from(id);
    }

    @MutationMapping
    public CommandResponsePayload updateComment(@Argument CommentUpdateInput input) {
        UpdateCommentRequest request = new UpdateCommentRequest(input.id(), input.content(), input.postId());
        UUID id = commandHandler.handle(new UpdateCommentCommand(request));
        return CommandResponsePayload.from(id);
    }

    @MutationMapping
    public CommandResponsePayload deleteComment(@Argument Long id) {
        DeleteCommentRequest request = new DeleteCommentRequest(id);
        UUID requestId = commandHandler.handle(new DeleteCommentCommand(request));
        return CommandResponsePayload.from(requestId);
    }
}
