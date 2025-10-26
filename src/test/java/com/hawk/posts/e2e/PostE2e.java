package com.hawk.posts.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hawk.posts.controllers.requests.CreatePostRequest;
import com.hawk.posts.controllers.requests.DeletePostRequest;
import com.hawk.posts.controllers.requests.UpdatePostRequest;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("testing")
class PostE2e {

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
    private PostRepositoryJpa postRepository;

    @BeforeEach
    void cleanDatabase() {
        postRepository.deleteAll();
    }

    @Test
    void shouldCreateUpdateAndDeletePost() throws Exception {
        // Create a post
        String title = "E2E post";
        String content = "Content";
        String createPayload = objectMapper.writeValueAsString(new CreatePostRequest(title, content));
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
                .andExpect(status().isAccepted());

        // Await post appears
        final Long[] postId = new Long[1];
        await().atMost(Duration.ofSeconds(10)).pollInterval(Duration.ofMillis(250)).untilAsserted(() -> {
            MvcResult result = mockMvc.perform(get("/api/posts")
                    .param("page", "0")
                    .param("size", "20"))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            JsonNode contentNode = root.get("content");
            assertThat(contentNode).isNotNull();
            assertThat(contentNode.size()).isEqualTo(1);
            JsonNode postNode = contentNode.get(0);
            assertThat(postNode.get("title").asText()).isEqualTo(title);
            assertThat(postNode.get("content").asText()).isEqualTo(content);
            postId[0] = postNode.get("id").asLong();
        });

        // Update the post
        String updatedTitle = title + " updated";
        String updatedContent = content + " updated";
        long updatedLikes = 42L;
        String updatePayload = objectMapper.writeValueAsString(new UpdatePostRequest(postId[0], updatedTitle, updatedContent, updatedLikes));
        mockMvc.perform(put("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload))
                .andExpect(status().isAccepted());

        // Await post update appears
        await().atMost(Duration.ofSeconds(10)).pollInterval(Duration.ofMillis(250)).untilAsserted(() -> {
            MvcResult result = mockMvc.perform(get("/api/posts")
                    .param("page", "0")
                    .param("size", "20"))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            JsonNode contentNode = root.get("content");
            assertThat(contentNode).isNotNull();
            assertThat(contentNode.size()).isEqualTo(1);
            JsonNode postNode = contentNode.get(0);
            assertThat(postNode.get("id").asLong()).isEqualTo(postId[0]);
            assertThat(postNode.get("title").asText()).isEqualTo(updatedTitle);
            assertThat(postNode.get("content").asText()).isEqualTo(updatedContent);
            assertThat(postNode.path("likes").asLong()).isEqualTo(updatedLikes);
        });

        // Delete the post
        String deletePayload = objectMapper.writeValueAsString(new DeletePostRequest(postId[0]));
        mockMvc.perform(delete("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(deletePayload))
                .andExpect(status().isAccepted());

        // Await post deletion
        await().atMost(Duration.ofSeconds(10)).pollInterval(Duration.ofMillis(250)).untilAsserted(() -> {
            MvcResult result = mockMvc.perform(get("/api/posts")
                    .param("page", "0")
                    .param("size", "20"))
                    .andExpect(status().isOk())
                    .andReturn();
            JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
            JsonNode contentNode = root.get("content");
            assertThat(contentNode).isNotNull();
            assertThat(contentNode.size()).isEqualTo(0);
        });
    }
}
