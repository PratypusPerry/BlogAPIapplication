package com.Pratyush.BlogAPIapp.UnitTests;

import com.Pratyush.BlogAPIapp.DTO.CommentDTO;
import com.Pratyush.BlogAPIapp.DTO.CommentResponse;
import com.Pratyush.BlogAPIapp.DTO.UpdatedCommentDTO;
import com.Pratyush.BlogAPIapp.Model.Comment;
import com.Pratyush.BlogAPIapp.Model.Post;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.CommentRepo;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentServiceTest {

    @Mock
    private UsersRepo usersRepo;

    @Mock
    private PostRepo postRepo;

    @Mock
    private CommentRepo commentRepo;

    @InjectMocks
    private CommentService commentService;

    private Users testUser;
    private Users otherUser;
    private Post testPost;
    private Comment testComment;

    @BeforeEach
    void setUp() {

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication())
                .thenReturn(new UsernamePasswordAuthenticationToken("testUser", null));
        SecurityContextHolder.setContext(securityContext);

        testUser = new Users();
        testUser.setId(1);
        testUser.setUsername("testUser");

        otherUser = new Users();
        otherUser.setId(2);
        otherUser.setUsername("otherUser");

        testPost = new Post();
        testPost.setId(1);
        testPost.setTitle("Post Title");
        testPost.setContent("Post Content");
        testPost.setAuthor(testUser);
        testPost.setUpdatedAt(LocalDateTime.now());

        testComment = new Comment();
        testComment.setId(1);
        testComment.setContent("Nice post!");
        testComment.setAuthor(testUser);
        testComment.setPost(testPost);

        lenient().when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }


    @Test
    void postComment_success() {
        CommentDTO dto = new CommentDTO(1, "Nice post!");

        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));
        when(commentRepo.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment arg = invocation.getArgument(0);
            arg.setId(5);
            return arg;
        });

        ResponseEntity<?> resp = commentService.postComment(dto);

        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertTrue(resp.getBody() instanceof CommentResponse);

        CommentResponse cr = (CommentResponse) resp.getBody();
        assertEquals(5, cr.getId());
        assertEquals("testUser", cr.getUsername());
        assertEquals(1, cr.getPostId());
        assertEquals("Nice post!", cr.getComment());
        assertNotNull(cr.getCreatedAt());
    }

    @Test
    void postComment_userNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(null);

        ResponseEntity<?> resp = commentService.postComment(new CommentDTO(1, "Hi"));

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("User not present", resp.getBody());
    }

    @Test
    void postComment_postNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.postComment(new CommentDTO(1, "Hi"));

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("Not processing", resp.getBody());
    }


    @Test
    void getComments_success() {
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));
        when(commentRepo.findByPost(testPost)).thenReturn(List.of(testComment));

        ResponseEntity<?> resp = commentService.getComments(1);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertTrue(resp.getBody() instanceof List<?>);

        List<?> list = (List<?>) resp.getBody();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof CommentResponse);

        CommentResponse cr = (CommentResponse) list.get(0);
        assertEquals(1, cr.getId());
        assertEquals("testUser", cr.getUsername());
        assertEquals(1, cr.getPostId());
        assertEquals("Nice post!", cr.getComment());
    }

    @Test
    void getComments_postNotFound() {
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.getComments(1);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("Not processing", resp.getBody());
    }


    @Test
    void getCommentById_success() {
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));

        ResponseEntity<?> resp = commentService.getCommentById(1);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody() instanceof CommentResponse);

        CommentResponse cr = (CommentResponse) resp.getBody();
        assertEquals(1, cr.getId());
        assertEquals("testUser", cr.getUsername());
        assertEquals(1, cr.getPostId());
        assertEquals("Nice post!", cr.getComment());
    }

    @Test
    void getCommentById_notFound() {
        when(commentRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.getCommentById(1);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("No such comment", resp.getBody());
    }


    @Test
    void updateComment_success_whenAuthorMatches() {
        UpdatedCommentDTO dto = new UpdatedCommentDTO("Updated content");

        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));
        when(commentRepo.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> resp = commentService.updateComment(1, dto);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody() instanceof CommentResponse);

        CommentResponse cr = (CommentResponse) resp.getBody();
        assertEquals("Updated content", cr.getComment());
        assertEquals("testUser", cr.getUsername());
    }

    @Test
    void updateComment_userNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(null);

        ResponseEntity<?> resp = commentService.updateComment(1, new UpdatedCommentDTO("X"));

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("User not present", resp.getBody());
    }

    @Test
    void updateComment_commentNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.updateComment(1, new UpdatedCommentDTO("X"));

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("No such comment", resp.getBody());
    }

    @Test
    void updateComment_forbidden_whenNotOwner() {
        // set comment author to other user
        testComment.setAuthor(otherUser);

        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));

        ResponseEntity<?> resp = commentService.updateComment(1, new UpdatedCommentDTO("X"));

        assertEquals(HttpStatus.FORBIDDEN, resp.getStatusCode());
        assertEquals("You are not the owner of this comment", resp.getBody());
    }


    @Test
    void deleteComment_success_whenCommentOwner() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
        verify(commentRepo, times(1)).delete(testComment);
    }

    @Test
    void deleteComment_success_whenPostOwner() {
        // make comment author different but post author is testUser
        testComment.setAuthor(otherUser);
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));
        when(postRepo.findById(1)).thenReturn(Optional.of(testPost));

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
        verify(commentRepo, times(1)).delete(testComment);
    }

    @Test
    void deleteComment_userNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(null);

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("User not present", resp.getBody());
    }

    @Test
    void deleteComment_commentNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("No such comment", resp.getBody());
    }

    @Test
    void deleteComment_postNotFound() {
        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));
        when(postRepo.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("Post not found!", resp.getBody());
        verify(commentRepo, never()).delete(any());
    }

    @Test
    void deleteComment_forbidden_whenNotAuthorized() {
        // comment author and post author are otherUser, logged-in is testUser => forbidden
        testComment.setAuthor(otherUser);
        Post otherPost = new Post();
        otherPost.setId(2);
        otherPost.setAuthor(otherUser);
        testComment.setPost(otherPost);

        when(usersRepo.findByUsername("testUser")).thenReturn(testUser);
        when(commentRepo.findById(1)).thenReturn(Optional.of(testComment));
        when(postRepo.findById(2)).thenReturn(Optional.of(otherPost));

        ResponseEntity<?> resp = commentService.deleteComment(1);

        assertEquals(HttpStatus.FORBIDDEN, resp.getStatusCode());
        assertEquals("You cannot delete this comment", resp.getBody());
        verify(commentRepo, never()).delete(any());
    }
}
