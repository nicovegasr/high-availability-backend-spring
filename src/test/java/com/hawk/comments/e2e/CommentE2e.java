package com.hawk.comments.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.hawk.comments.controllers.requests.CreateCommentRequest;
import com.hawk.comments.controllers.requests.DeleteCommentRequest;
import com.hawk.comments.controllers.requests.UpdateCommentRequest;
import com.hawk.comments.persistence.repositories.CommentRepositoryJpa;
import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("testing")
class CommentE2e {
    private static final DockerImageName RABBIT_IMAGE = DockerImageName.parse("rabbitmq:3.13-management-alpine");

    @Container
    static final RabbitMQContainer rabbitContainer = new RabbitMQContainer(RABBIT_IMAGE);

    @DynamicPropertySource
    static void configureRabbit(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbitContainer::getHost);
        registry.add("spring.rabbitmq.port", rabbitContainer::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbitContainer::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitContainer::getAdminPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CommentRepositoryJpa commentRepository;

    @Autowired
    private PostRepositoryJpa postRepository;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        postRepository.deleteAll();
    }

    @Test
    void shouldCreateUpdateAndDeleteComment() throws Exception {
        // Create a post in the DB (a comment needs a postId)
        PostEntity post = PostEntity.builder()
                .content("Test post content")
                .title("Test Post")
                .likes(0)
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .build();
        Long postId = postRepository.save(post).getId();

        // Create a comment for that post
        String initialContent = "Initial comment content";
        CreateCommentRequest createRequest = new CreateCommentRequest(postId, initialContent);
        String createPayload = objectMapper.writeValueAsString(createRequest);

        mockMvc.perform(post("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
                .andExpect(status().isAccepted());

        AtomicReference<Long> commentIdRef = new AtomicReference<>();

        // Await until GET returns the created comment
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofMillis(250))
                .untilAsserted(() -> {
                    MvcResult result = mockMvc.perform(get("/api/comments")
                            .param("page", "0")
                            .param("size", "20"))
                            .andExpect(status().isOk())
                            .andReturn();

                    JsonNode root = objectMapper
                            .readTree(result.getResponse().getContentAsString());
                    ArrayNode content = (ArrayNode) root.get("content");
                    assertThat(content).hasSize(1);

                    JsonNode commentNode = content.get(0);
                    assertThat(commentNode.get("content").asText()).isEqualTo(initialContent);
                    assertThat(commentNode.get("postId").asLong()).isEqualTo(postId);

                    commentIdRef.set(commentNode.get("id").asLong());
                });

        Long commentId = commentIdRef.get();

        // Update the comment
        String updatedContent = "Updated comment content";
        UpdateCommentRequest updateRequest = new UpdateCommentRequest(commentId, updatedContent, postId);
        String updatePayload = objectMapper.writeValueAsString(updateRequest);

        mockMvc.perform(put("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload))
                .andExpect(status().isAccepted());

        // Await until GET shows the comment updated
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofMillis(250))
                .untilAsserted(() -> {
                    MvcResult result = mockMvc.perform(get("/api/comments")
                            .param("page", "0")
                            .param("size", "20"))
                            .andExpect(status().isOk())
                            .andReturn();

                    JsonNode root = objectMapper
                            .readTree(result.getResponse().getContentAsString());
                    ArrayNode content = (ArrayNode) root.get("content");
                    assertThat(content).hasSize(1);

                    JsonNode commentNode = content.get(0);
                    assertThat(commentNode.get("content").asText()).isEqualTo(updatedContent);
                    assertThat(commentNode.get("postId").asLong()).isEqualTo(postId);
                });

        // Delete the comment
        DeleteCommentRequest deleteRequest = new DeleteCommentRequest(commentId);
        String deletePayload = objectMapper.writeValueAsString(deleteRequest);

        mockMvc.perform(delete("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(deletePayload))
                .andExpect(status().isAccepted());

        // Await until GET returns empty list
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofMillis(250))
                .untilAsserted(() -> {
                    MvcResult result = mockMvc.perform(get("/api/comments")
                            .param("page", "0")
                            .param("size", "20"))
                            .andExpect(status().isOk())
                            .andReturn();

                    JsonNode root = objectMapper
                            .readTree(result.getResponse().getContentAsString());
                    ArrayNode content = (ArrayNode) root.get("content");
                    assertThat(content).isEmpty();
                });
    }
}