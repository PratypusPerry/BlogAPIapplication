package com.Pratyush.BlogAPIapp.IntegrationTests;

import com.Pratyush.BlogAPIapp.DTO.*;
import com.Pratyush.BlogAPIapp.Model.Users;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BlogAPIIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private static String token;
    private static int postId;
    private static int commentId;


    private String baseUrl(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    @Order(1)
    void testRegisterUser() {
        Users user = new Users();
        user.setUsername("Pratty");
        user.setPassword("P@123");
        user.setEmail("prat@mail.com");

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                baseUrl("/auth/register"), user, AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getJwtToken()).isNotNull();

        token = response.getBody().getJwtToken(); // Save JWT for further requests
    }

    @Test
    @Order(2)
    void testCreatePost() {
        PostDTO postDTO = new PostDTO();
        postDTO.setTitle("Integration Test Post");
        postDTO.setContent("This is a post created during integration testing.");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<PostDTO> request = new HttpEntity<>(postDTO, headers);

        ResponseEntity<PostResponse> response = restTemplate.exchange(
                baseUrl("/posts/"), HttpMethod.POST, request, PostResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        postId = response.getBody().getId();
    }

    @Test
    @Order(3)
    void testGetPostById() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<PostResponse> response = restTemplate.exchange(
                baseUrl("/posts/" + postId), HttpMethod.GET, request, PostResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody().getTitle()).isEqualTo("Integration Test Post");
    }

    @Test
    @Order(4)
    void testCreateComment() {
        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setPostId(postId);
        commentDTO.setComment("This is a test comment.");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<CommentDTO> request = new HttpEntity<>(commentDTO, headers);

        ResponseEntity<CommentResponse> response = restTemplate.exchange(
                baseUrl("/comments/"), HttpMethod.POST, request, CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        commentId = response.getBody().getId();
    }

    @Test
    @Order(5)
    void testGetCommentById() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<CommentResponse> response = restTemplate.exchange(
                baseUrl("/comments/" + commentId), HttpMethod.GET, request, CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getComment()).isEqualTo("This is a test comment.");
    }

    @Test
    @Order(6)
    void testUpdateComment() {
        UpdatedCommentDTO updatedComment = new UpdatedCommentDTO();
        updatedComment.setUpdatedComment("Updated comment content.");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<UpdatedCommentDTO> request = new HttpEntity<>(updatedComment, headers);

        ResponseEntity<CommentResponse> response = restTemplate.exchange(
                baseUrl("/comments/" + commentId), HttpMethod.PUT, request, CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getComment()).isEqualTo("Updated comment content.");
    }

    @Test
    @Order(7)
    void testDeleteComment() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Void> response = restTemplate.exchange(
                baseUrl("/comments/" + commentId), HttpMethod.DELETE, request, Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @Order(8)
    void testDeletePost() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Void> response = restTemplate.exchange(
                baseUrl("/posts/" + postId), HttpMethod.DELETE, request, Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
