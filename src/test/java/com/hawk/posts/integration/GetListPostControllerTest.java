package com.hawk.posts.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.hawk.posts.persistence.entity.PostEntity;
import com.hawk.posts.persistence.entity.PostEntity.PostEntityBuilder;
import com.hawk.posts.persistence.repository.PostRepositoryJpa;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("testing")
class GetListPostControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    PostRepositoryJpa repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
        OffsetDateTime now = OffsetDateTime.now();
        PostEntityBuilder builder = PostEntity.builder()
                .id(null)
                .title("Hello World")
                .content("Body");
        repository.saveAll(List.of(
                builder
                        .likes(15)
                        .createdAt(now.minusDays(2))
                        .lastModifiedDate(now)
                        .comments(null)
                        .build(),
                builder
                        .title("Newest Post")
                        .likes(8)
                        .createdAt(now.minusHours(1))
                        .lastModifiedDate(now)
                        .comments(null)
                        .build(),
                builder
                        .title("Most likes Post")
                        .likes(20)
                        .createdAt(now.minusDays(1))
                        .lastModifiedDate(now)
                        .comments(null)
                        .build(),
                builder
                        .title("Less likes")
                        .likes(5)
                        .createdAt(now.minusDays(3))
                        .lastModifiedDate(now)
                        .comments(null)
                        .build()));
    }

    @Test
    void testSortByCreatedAtDesc() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("sort", "createdAt")
                .param("order", "DESC")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Newest Post"));
    }

    @Test
    void testSortByCreatedAtAsc() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("sort", "createdAt")
                .param("order", "ASC")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Less likes"));
    }

    @Test
    void testSortByLikesAsc() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("sort", "likes")
                .param("order", "ASC")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Less likes"));
    }

    @Test
    void testSortByLikesDesc() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("sort", "likes")
                .param("order", "DESC")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Most likes Post"));
    }

    @Test
    void testFilterByMinLikes() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("minLikes", "10")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].likes").value(Matchers.greaterThanOrEqualTo(10)))
                .andExpect(jsonPath("$.content[1].likes").value(Matchers.greaterThanOrEqualTo(10)))
                .andExpect(jsonPath("$.content[2]").doesNotExist());
    }

    @Test
    void testFilterByTitleSubstring() throws Exception {
        mockMvc.perform(get("/api/posts")
                .param("title", "Less")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title", Matchers.containsString("Less likes")))
                .andExpect(jsonPath("$.content[1]").doesNotExist());
    }

    @Test
    void testCombinedFilters() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        String from = now.minusDays(3).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String to = now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        mockMvc.perform(get("/api/posts")
                .param("sort", "createdAt")
                .param("order", "DESC")
                .param("minLikes", "10")
                .param("title", "Post")
                .param("from", from)
                .param("to", to)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].likes").value(Matchers.greaterThanOrEqualTo(10)))
                .andExpect(jsonPath("$.content[0].title", Matchers.containsString("Post")))
                .andExpect(jsonPath("$.content[1]").doesNotExist());
    }
}