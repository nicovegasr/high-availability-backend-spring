package com.hawk.comments.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.hawk.comments.persistence.entity.CommentEntity;
import com.hawk.comments.persistence.repositories.CommentRepositoryJpa;
import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("testing")
public class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CommentRepositoryJpa repository;

    @Autowired
    private PostRepositoryJpa postRepository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
        postRepository.deleteAll();
        PostEntity post = PostEntity.builder()
                .id(null)
                .title("Post for comments")
                .content("Some content")
                .createdAt(OffsetDateTime.now())
                .lastModifiedDate(OffsetDateTime.now())
                .likes(0L)
                .build();
        post = postRepository.save(post);
        repository.saveAll(List.of(
                CommentEntity.builder()
                        .content("First comment")
                        .createdAt(OffsetDateTime.now())
                        .lastModifiedDate(OffsetDateTime.now())
                        .post(post)
                        .build(),
                CommentEntity.builder()
                        .content("Second comment")
                        .createdAt(OffsetDateTime.now())
                        .lastModifiedDate(OffsetDateTime.now())
                        .post(post)
                        .build(),
                CommentEntity.builder()
                        .content("Third comment")
                        .createdAt(OffsetDateTime.now())
                        .lastModifiedDate(OffsetDateTime.now())
                        .post(post)
                        .build()));
    }

    @Test
    void shouldReturnPagedComments() throws Exception {
        mockMvc.perform(get("/api/comments")
                .param("page", "0")
                .param("size", "2")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].content").value("First comment"))
                .andExpect(jsonPath("$.content[1].content").value("Second comment"))
                .andExpect(jsonPath("$.content[2]").doesNotExist());
    }
}
