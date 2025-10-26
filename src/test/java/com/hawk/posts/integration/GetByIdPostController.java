package com.hawk.posts.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.hawk.posts.domain.exceptions.InconsistentPostDataException;
import com.hawk.posts.domain.exceptions.PostNotFoundException;
import com.hawk.posts.domain.model.Post;
import com.hawk.posts.domain.repositories.PostRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("testing")
class GetByIdPostController {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostRepository postRepository;

    @Test
    @DisplayName("GET /api/posts/{id} -> 200 OK if post exists")
    void getPostByIdReturnsOkWhenPostExists() throws Exception {
        Post mockedPost = Mockito.mock(Post.class);
        when(postRepository.findById(any(Long.class))).thenReturn(mockedPost);

        mockMvc.perform(get("/api/posts/{id}", 1L)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(postRepository).findById(any(Long.class));
    }

    @Test
    @DisplayName("GET /api/posts/{id} -> 404 NOT FOUND if post does not exist")
    void getPostByIdReturnsNotFoundWhenPostDoesNotExist() throws Exception {
        when(postRepository.findById(any(Long.class)))
                .thenThrow(new PostNotFoundException("1"));

        mockMvc.perform(get("/api/posts/{id}", 1L)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Post with id: '1' not found."));

        verify(postRepository).findById(any(Long.class));
    }

    @Test
    @DisplayName("GET /api/posts/{id} -> 500 Internal server error if database fails.")
    void getPostByIdReturnsBadRequestOnNonCheckError() throws Exception {
        when(postRepository.findById(any(Long.class)))
                .thenThrow(new RuntimeException("Any non check error in getter."));

        mockMvc.perform(get("/api/posts/{id}", 99L)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());

        verify(postRepository).findById(any(Long.class));
    }

    @Test
    @DisplayName("GET /api/posts/{id} -> 500 Internal server error if database fails.")
    void getPostByIdReturnsBadRequestOnDomainValidationError() throws Exception {
        when(postRepository.findById(any(Long.class)))
                .thenThrow(new InconsistentPostDataException(1L));

        mockMvc.perform(get("/api/posts/{id}", 1L)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Unexpected error: Inconsistent data in DB for Post id= " + 1L));

        verify(postRepository).findById(any(Long.class));
    }

}