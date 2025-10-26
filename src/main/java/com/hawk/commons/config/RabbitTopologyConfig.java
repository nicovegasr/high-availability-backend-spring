package com.hawk.commons.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {

    @Value("${rabbit.posts.exchange}")
    private String postsExchange;

    @Value("${rabbit.posts.queues.create}")
    private String createQueue;

    @Value("${rabbit.posts.queues.update}")
    private String updateQueue;

    @Value("${rabbit.posts.queues.delete}")
    private String deleteQueue;

    @Value("${rabbit.posts.routing.create}")
    private String createRoutingKey;

    @Value("${rabbit.posts.routing.update}")
    private String updateRoutingKey;

    @Value("${rabbit.posts.routing.delete}")
    private String deleteRoutingKey;

    @Value("${rabbit.posts.dlx}")
    private String postsDlx;

    @Value("${rabbit.comments.exchange}")
    private String commentsExchange;

    @Value("${rabbit.comments.queues.create}")
    private String createCommentQueue;

    @Value("${rabbit.comments.queues.update}")
    private String updateCommentQueue;

    @Value("${rabbit.comments.queues.delete}")
    private String deleteCommentQueue;

    @Value("${rabbit.comments.routing.create}")
    private String createCommentRoutingKey;

    @Value("${rabbit.comments.routing.update}")
    private String updateCommentRoutingKey;

    @Value("${rabbit.comments.routing.delete}")
    private String deleteCommentRoutingKey;

    @Value("${rabbit.comments.dlx}")
    private String commentsDlx;

    @Bean
    public TopicExchange postsExchange() {
        return new TopicExchange(postsExchange, true, false);
    }

    @Bean
    public TopicExchange postsDlxExchange() {
        return new TopicExchange(postsDlx, true, false);
    }

    @Bean
    public TopicExchange commentsExchange() {
        return new TopicExchange(commentsExchange, true, false);
    }

    @Bean
    public TopicExchange commentsDlxExchange() {
        return new TopicExchange(commentsDlx, true, false);
    }

    @Bean
    public Queue createPostQueue() {
        return QueueBuilder.durable(createQueue)
                .withArgument("x-dead-letter-exchange", postsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(createQueue))
                .build();
    }

    @Bean
    public Queue updatePostQueue() {
        return QueueBuilder.durable(updateQueue)
                .withArgument("x-dead-letter-exchange", postsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(updateQueue))
                .build();
    }

    @Bean
    public Queue deletePostQueue() {
        return QueueBuilder.durable(deleteQueue)
                .withArgument("x-dead-letter-exchange", postsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(deleteQueue))
                .build();
    }

    @Bean
    public Queue createPostDlq() {
        return QueueBuilder.durable(dlqName(createQueue)).build();
    }

    @Bean
    public Queue updatePostDlq() {
        return QueueBuilder.durable(dlqName(updateQueue)).build();
    }

    @Bean
    public Queue deletePostDlq() {
        return QueueBuilder.durable(dlqName(deleteQueue)).build();
    }

    @Bean
    public Queue createCommentQueue() {
        return QueueBuilder.durable(createCommentQueue)
                .withArgument("x-dead-letter-exchange", commentsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(createCommentQueue))
                .build();
    }

    @Bean
    public Queue updateCommentQueue() {
        return QueueBuilder.durable(updateCommentQueue)
                .withArgument("x-dead-letter-exchange", commentsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(updateCommentQueue))
                .build();
    }

    @Bean
    public Queue deleteCommentQueue() {
        return QueueBuilder.durable(deleteCommentQueue)
                .withArgument("x-dead-letter-exchange", commentsDlx)
                .withArgument("x-dead-letter-routing-key", dlqRouting(deleteCommentQueue))
                .build();
    }

    @Bean
    public Queue createCommentDlq() {
        return QueueBuilder.durable(dlqName(createCommentQueue)).build();
    }

    @Bean
    public Queue updateCommentDlq() {
        return QueueBuilder.durable(dlqName(updateCommentQueue)).build();
    }

    @Bean
    public Queue deleteCommentDlq() {
        return QueueBuilder.durable(dlqName(deleteCommentQueue)).build();
    }

    @Bean
    public Binding bindCreatePostQueue(Queue createPostQueue, TopicExchange postsExchange) {
        return BindingBuilder.bind(createPostQueue).to(postsExchange).with(createRoutingKey);
    }

    @Bean
    public Binding bindUpdatePostQueue(Queue updatePostQueue, TopicExchange postsExchange) {
        return BindingBuilder.bind(updatePostQueue).to(postsExchange).with(updateRoutingKey);
    }

    @Bean
    public Binding bindDeletePostQueue(Queue deletePostQueue, TopicExchange postsExchange) {
        return BindingBuilder.bind(deletePostQueue).to(postsExchange).with(deleteRoutingKey);
    }

    @Bean
    public Binding bindCreatePostDlq(Queue createPostDlq, TopicExchange postsDlxExchange) {
        return BindingBuilder.bind(createPostDlq).to(postsDlxExchange).with(dlqRouting(createQueue));
    }

    @Bean
    public Binding bindUpdatePostDlq(Queue updatePostDlq, TopicExchange postsDlxExchange) {
        return BindingBuilder.bind(updatePostDlq).to(postsDlxExchange).with(dlqRouting(updateQueue));
    }

    @Bean
    public Binding bindDeletePostDlq(Queue deletePostDlq, TopicExchange postsDlxExchange) {
        return BindingBuilder.bind(deletePostDlq).to(postsDlxExchange).with(dlqRouting(deleteQueue));
    }

    @Bean
    public Binding bindCreateCommentQueue(Queue createCommentQueue, TopicExchange commentsExchange) {
        return BindingBuilder.bind(createCommentQueue).to(commentsExchange).with(createCommentRoutingKey);
    }

    @Bean
    public Binding bindUpdateCommentQueue(Queue updateCommentQueue, TopicExchange commentsExchange) {
        return BindingBuilder.bind(updateCommentQueue).to(commentsExchange).with(updateCommentRoutingKey);
    }

    @Bean
    public Binding bindDeleteCommentQueue(Queue deleteCommentQueue, TopicExchange commentsExchange) {
        return BindingBuilder.bind(deleteCommentQueue).to(commentsExchange).with(deleteCommentRoutingKey);
    }

    @Bean
    public Binding bindCreateCommentDlq(Queue createCommentDlq, TopicExchange commentsDlxExchange) {
        return BindingBuilder.bind(createCommentDlq).to(commentsDlxExchange).with(dlqRouting(createCommentQueue));
    }

    @Bean
    public Binding bindUpdateCommentDlq(Queue updateCommentDlq, TopicExchange commentsDlxExchange) {
        return BindingBuilder.bind(updateCommentDlq).to(commentsDlxExchange).with(dlqRouting(updateCommentQueue));
    }

    @Bean
    public Binding bindDeleteCommentDlq(Queue deleteCommentDlq, TopicExchange commentsDlxExchange) {
        return BindingBuilder.bind(deleteCommentDlq).to(commentsDlxExchange).with(dlqRouting(deleteCommentQueue));
    }

    private String dlqName(String queue) {
        return queue + ".dlq";
    }

    private String dlqRouting(String queue) {
        return queue + ".dlq";
    }
}
