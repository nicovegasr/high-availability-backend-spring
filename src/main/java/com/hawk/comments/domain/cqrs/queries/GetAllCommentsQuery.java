package com.hawk.comments.domain.cqrs.queries;

public record GetAllCommentsQuery(int page, int size) {
}