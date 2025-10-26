package com.hawk.graphql.posts;

import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.hawk.graphql.common.CommandResponsePayload;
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

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PostGraphQlController {

    private final PostQueryHandler queryHandler;
    private final PostCommandHandler commandHandler;

    @QueryMapping
    public PostPayload post(@Argument Long id) {
        Post post = queryHandler.handle(new GetPostByIdQuery(id));
        return PostPayload.from(post);
    }

    @QueryMapping
    public PostPagePayload posts(@Argument PostFilterInput filter) {
        PostFilterInput effective = filter != null ? filter : PostFilterInput.DEFAULT;

        OffsetDateTime from = parseDate(effective.from(), "from");
        OffsetDateTime to = parseDate(effective.to(), "to");

        Page<Post> page = queryHandler.handle(new GetPostListQuery(
                effective.pageOrDefault(),
                effective.sizeOrDefault(),
                effective.sortOrDefault().property(),
                effective.orderOrDefault().name(),
                from,
                to,
                effective.minLikesAsLong(),
                effective.title()));

        return PostPagePayload.from(page);
    }

    @MutationMapping
    public CommandResponsePayload createPost(@Argument PostCreateInput input) {
        CreatePostRequest request = new CreatePostRequest(input.title(), input.content());
        UUID id = commandHandler.handle(new CreatePostCommand(request));
        return CommandResponsePayload.from(id);
    }

    @MutationMapping
    public CommandResponsePayload updatePost(@Argument PostUpdateInput input) {
        Long likes = input.likes() != null ? input.likes().longValue() : null;
        UpdatePostRequest request = new UpdatePostRequest(input.id(), input.title(), input.content(), likes);
        UUID id = commandHandler.handle(new UpdatePostCommand(request));
        return CommandResponsePayload.from(id);
    }

    @MutationMapping
    public CommandResponsePayload deletePost(@Argument Long id) {
        DeletePostRequest request = new DeletePostRequest(id);
        UUID requestId = commandHandler.handle(new DeletePostCommand(request));
        return CommandResponsePayload.from(requestId);
    }

    private OffsetDateTime parseDate(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid ISO-8601 date for '" + fieldName + "': " + value);
        }
    }
}
