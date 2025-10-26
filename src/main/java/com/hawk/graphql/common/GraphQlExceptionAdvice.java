package com.hawk.graphql.common;

import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;

import com.hawk.comments.domain.exceptions.CommentInvalidFormatDomainException;
import com.hawk.comments.domain.exceptions.CommentNotFoundException;
import com.hawk.comments.domain.exceptions.InconsistentCommentDataException;
import com.hawk.posts.domain.exceptions.InconsistentPostDataException;
import com.hawk.posts.domain.exceptions.PostInvalidFormatDomainException;
import com.hawk.posts.domain.exceptions.PostNotFoundException;

import graphql.GraphQLError;
import graphql.ErrorClassification;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

/**
 * GraphQL equivalent of the REST {@link com.hawk.commons.handlers.GlobalExceptionHandler}.
 * Maps domain exceptions to consistent GraphQL error responses.
 */
@ControllerAdvice
public class GraphQlExceptionAdvice {

    @GraphQlExceptionHandler({
            PostInvalidFormatDomainException.class,
            CommentInvalidFormatDomainException.class
    })
    public GraphQLError handleInvalid(RuntimeException ex, DataFetchingEnvironment environment) {
        return buildError(ex.getMessage(), GraphQlErrorType.BAD_REQUEST, environment);
    }

    @GraphQlExceptionHandler({
            PostNotFoundException.class,
            CommentNotFoundException.class
    })
    public GraphQLError handleNotFound(RuntimeException ex, DataFetchingEnvironment environment) {
        return buildError(ex.getMessage(), GraphQlErrorType.NOT_FOUND, environment);
    }

    @GraphQlExceptionHandler({
            Exception.class,
            InconsistentPostDataException.class,
            InconsistentCommentDataException.class
    })
    public GraphQLError handleGeneric(Exception ex, DataFetchingEnvironment environment) {
        return buildError("Unexpected error: " + ex.getMessage(), GraphQlErrorType.INTERNAL_SERVER_ERROR, environment);
    }

    private GraphQLError buildError(String message, ErrorClassification errorType, DataFetchingEnvironment environment) {
        return GraphqlErrorBuilder.newError(environment)
                .message(message)
                .errorType(errorType)
                .build();
    }

    private enum GraphQlErrorType implements ErrorClassification {
        BAD_REQUEST,
        NOT_FOUND,
        INTERNAL_SERVER_ERROR
    }
}
