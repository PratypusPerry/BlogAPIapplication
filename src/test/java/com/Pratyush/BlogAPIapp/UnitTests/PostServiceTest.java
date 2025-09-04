package com.Pratyush.BlogAPIapp.UnitTests;

import com.Pratyush.BlogAPIapp.DTO.PostDTO;
import com.Pratyush.BlogAPIapp.DTO.PostResponse;
import com.Pratyush.BlogAPIapp.Model.Post;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.PostRepo;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PostServiceTest {

    @Mock
    private PostRepo postRepo;

    @Mock
    private UsersRepo usersRepo;

    @InjectMocks
    private PostService postService;

    private Users testUser;
    private Post testPost;

    @BeforeEach
    void setUp() {

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication())
                .thenReturn(new UsernamePasswordAuthenticationToken("testUser", null));
        SecurityContextHolder.setContext(securityContext);

        testUser = new Users();
        testUser.setUsername("testUser");

        testPost = new Post();
        testPost.setId(1);
        testPost.setTitle("Title");
        testPost.setContent("Content");
        testPost.setAuthor(testUser);
        testPost.setUpdatedAt(LocalDateTime.now());

        lenient().when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }


    @Test
    void postBlog_Success() {
        PostDTO dto = new PostDTO("New Title", "New Content", null);

        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(postRepo.save(any(Post.class))).thenAnswer(invocation -> {
            Post p = invocation.getArgument(0);
            p.setId(42);
            p.setUpdatedAt(LocalDateTime.now());
            return p;
        });

        ResponseEntity<?> response = postService.postBlog(dto);

        assertEquals(201, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof PostResponse);

        PostResponse body = (PostResponse) response.getBody();
        assertEquals("New Title", body.getTitle());
        assertEquals("New Content", body.getContent());
        assertEquals("testUser", body.getUsername());
        assertNotNull(body.getDefinedAt());
    }

    @Test
    void postBlog_UserNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(null);

        ResponseEntity<?> response = postService.postBlog(new PostDTO("Title", "Content", null));

        assertEquals(404, response.getStatusCodeValue());
        assertEquals("User not present", response.getBody());
    }


    @Test
    void getAllBlogs_ReturnsMappedResponses() {
        when(postRepo.findAll()).thenReturn(List.of(testPost));

        ResponseEntity<?> response = postService.getAllBlogs();

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof List<?>);

        List<?> body = (List<?>) response.getBody();
        assertEquals(1, body.size());
        assertTrue(body.get(0) instanceof PostResponse);

        PostResponse pr = (PostResponse) body.get(0);
        assertEquals("Title", pr.getTitle());
        assertEquals("Content", pr.getContent());
        assertEquals("testUser", pr.getUsername());
    }


    @Test
    void getPostById_Found() {
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> response = postService.getPostById(1);

        assertEquals(202, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof PostResponse);

        PostResponse body = (PostResponse) response.getBody();
        assertEquals("Content", body.getContent());
        assertEquals("testUser", body.getUsername());
    }

    @Test
    void getPostById_NotFound() {
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> response = postService.getPostById(1);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Not processing", response.getBody());
    }


    @Test
    void updatePostById_Success_WhenAuthorMatches() {
        PostDTO updateDTO = new PostDTO("Updated Title", "Updated Content", null);
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));
        when(postRepo.save(any(Post.class))).thenReturn(testPost);

        ResponseEntity<?> response = postService.updatePostById(1, updateDTO);

        assertEquals(202, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof PostResponse);

        PostResponse body = (PostResponse) response.getBody();
        assertEquals("Updated Title", body.getTitle());
        assertEquals("Updated Content", body.getContent());
        assertEquals("testUser", body.getUsername());
    }

    @Test
    void updatePostById_Forbidden_WhenAuthorDiffers() {
        Users other = new Users();
        other.setUsername("someoneElse");
        testPost.setAuthor(other);
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> response = postService.updatePostById(1, new PostDTO("X", "Y", null));

        assertEquals(403, response.getStatusCodeValue());
        assertEquals("You are not the author of this post", response.getBody());
    }

    @Test
    void updatePostById_BadRequest_WhenPostMissing() {
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> response = postService.updatePostById(1, new PostDTO("X", "Y", null));

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Not processing", response.getBody());
    }


    @Test
    void deletePostById_NoContent_WhenAuthorMatches() {
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> response = postService.deletePostById(1);

        assertEquals(204, response.getStatusCodeValue());
        verify(postRepo, times(1)).delete(testPost);
    }

    @Test
    void deletePostById_Forbidden_WhenAuthorDiffers() {
        Users other = new Users();
        other.setUsername("notOwner");
        testPost.setAuthor(other);
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> response = postService.deletePostById(1);

        assertEquals(403, response.getStatusCodeValue());
        assertEquals("You are not the author of this post", response.getBody());
        verify(postRepo, never()).delete(any());
    }

    @Test
    void deletePostById_BadRequest_WhenPostMissing() {
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> response = postService.deletePostById(1);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Not processing", response.getBody());
        verify(postRepo, never()).delete(any());
    }


    @Test
    void getPostsByUsername_Success() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(postRepo.findByAuthor(testUser)).thenReturn(List.of(testPost));

        ResponseEntity<?> response = postService.getPostsByUsername("testUser");

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof List<?>);

        List<?> body = (List<?>) response.getBody();
        assertEquals(1, body.size());
        assertTrue(body.get(0) instanceof PostResponse);

        PostResponse pr = (PostResponse) body.get(0);
        assertEquals("Title", pr.getTitle());
        assertEquals("Content", pr.getContent());
        assertEquals("testUser", pr.getUsername());
    }

    @Test
    void getPostsByUsername_UserNotFound() {
        when(usersRepo.findByUsername("ghost")).thenReturn(null);

        ResponseEntity<?> response = postService.getPostsByUsername("ghost");

        assertEquals(404, response.getStatusCodeValue());
        assertEquals("User not present", response.getBody());
    }
}
