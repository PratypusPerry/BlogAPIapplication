package com.Pratyush.BlogAPIapp.Service;

import com.Pratyush.BlogAPIapp.DTO.CommentDTO;
import com.Pratyush.BlogAPIapp.DTO.CommentResponse;
import com.Pratyush.BlogAPIapp.DTO.UpdatedCommentDTO;
import com.Pratyush.BlogAPIapp.Model.Comment;
import com.Pratyush.BlogAPIapp.Model.Post;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.CommentRepo;
import com.Pratyush.BlogAPIapp.Repo.PostRepo;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CommentService {


    UsersRepo usersRepo;
    PostRepo postRepo;
    CommentRepo commentRepo;

    public CommentService(UsersRepo usersRepo, PostRepo postRepo, CommentRepo commentRepo) {
        this.usersRepo = usersRepo;
        this.postRepo = postRepo;
        this.commentRepo = commentRepo;
    }

    public ResponseEntity<?> postComment(CommentDTO commentDTO) {

        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Users author = usersRepo.findByUsername(loggedInUsername);

        if (author == null) {
            return new ResponseEntity<>("User not present", HttpStatus.NOT_FOUND);
        }

        Optional<Post> postOptional=postRepo.findById(commentDTO.getPostId());

        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Not processing", HttpStatus.BAD_REQUEST);
        }
        Post p=postOptional.get();

        Comment comment=new Comment(p,
                author,
                commentDTO.getComment());

        commentRepo.save(comment);

        CommentResponse cr=new CommentResponse(comment.getId(),
                author.getUsername(),
                p.getId(),
                comment.getContent(),
                comment.getCreatedAt());

        return new ResponseEntity<>(cr,HttpStatus.CREATED);
    }


    public ResponseEntity<?> getComments(int postId) {

        Optional<Post> postOptional=postRepo.findById(postId);

        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Not processing", HttpStatus.BAD_REQUEST);
        }
        Post p=postOptional.get();

        List<Comment> comments=commentRepo.findByPost(p);
        List<CommentResponse> cr=new ArrayList<>();

        for(Comment comment: comments)
        {
            CommentResponse response=new CommentResponse(
                    comment.getId(),
                    comment.getAuthor().getUsername(),
                    postId,
                    comment.getContent(),
                    comment.getCreatedAt()
            );
            cr.add(response);
        }

        return new ResponseEntity<>(cr,HttpStatus.OK);
    }


    public ResponseEntity<?> getCommentById(int id) {
        Optional<Comment> commentOptional=commentRepo.findById(id);

        if (commentOptional.isEmpty()) {
            return new ResponseEntity<>("No such comment", HttpStatus.NOT_FOUND);
        }
        Comment comment=commentOptional.get();

        CommentResponse response=new CommentResponse(
                comment.getId(),
                comment.getAuthor().getUsername(),
                comment.getPost().getId(),
                comment.getContent(),
                comment.getCreatedAt()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    public ResponseEntity<?> updateComment(int id, UpdatedCommentDTO comm)
    {
        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Users author = usersRepo.findByUsername(loggedInUsername);

        if (author == null) {
            return new ResponseEntity<>("User not present", HttpStatus.NOT_FOUND);
        }

        Optional<Comment> commentOptional=commentRepo.findById(id);

        if (commentOptional.isEmpty()) {
            return new ResponseEntity<>("No such comment", HttpStatus.NOT_FOUND);
        }
        Comment comment=commentOptional.get();

        if(author.getId() !=comment.getAuthor().getId())
            return new ResponseEntity<>("You are not the owner of this comment", HttpStatus.FORBIDDEN);

        comment.setContent(comm.getUpdatedComment());

        commentRepo.save(comment);

        CommentResponse response=new CommentResponse(
                comment.getId(),
                comment.getAuthor().getUsername(),
                comment.getPost().getId(),
                comment.getContent(),
                comment.getCreatedAt()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    public ResponseEntity<?> deleteComment(int id)
    {
        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Users loggedInUser = usersRepo.findByUsername(loggedInUsername);

        if (loggedInUser == null) {
            return new ResponseEntity<>("User not present", HttpStatus.NOT_FOUND);
        }

        Optional<Comment> commentOptional=commentRepo.findById(id);

        if (commentOptional.isEmpty()) {
            return new ResponseEntity<>("No such comment", HttpStatus.NOT_FOUND);
        }
        Comment comment=commentOptional.get();

        Users commentUser=comment.getAuthor();

        Optional<Post> postOptional=postRepo.findById(comment.getPost().getId());

        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Post not found!", HttpStatus.NOT_FOUND);
        }
        Post p=postOptional.get();

        Users postUser=p.getAuthor();

        if(!(loggedInUsername.equals(commentUser.getUsername()) || loggedInUsername.equals(postUser.getUsername())))
            return new ResponseEntity<>("You cannot delete this comment",HttpStatus.FORBIDDEN);

        commentRepo.delete(comment);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
