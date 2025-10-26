package com.hawk.graphql.common;

import java.util.UUID;

/**
 * GraphQL payload wrapping the asynchronous command request identifier.
 */
public record CommandResponsePayload(String requestId) {

    public static CommandResponsePayload from(UUID id) {
        return new CommandResponsePayload(id.toString());
    }
}
