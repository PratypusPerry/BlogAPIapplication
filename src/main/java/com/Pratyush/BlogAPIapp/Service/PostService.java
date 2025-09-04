package com.Pratyush.BlogAPIapp.Service;

import com.Pratyush.BlogAPIapp.DTO.PostDTO;
import com.Pratyush.BlogAPIapp.DTO.PostResponse;
import com.Pratyush.BlogAPIapp.Model.Post;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.PostRepo;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {


    PostRepo postRepo;
    UsersRepo usersRepo;

    public PostService(PostRepo postRepo, UsersRepo usersRepo) {
        this.postRepo = postRepo;
        this.usersRepo = usersRepo;
    }

    public ResponseEntity<?> postBlog(PostDTO postDTO) {
        try{
            String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            Users author = usersRepo.findByUsername(loggedInUsername);

            if (author == null) {
                return new ResponseEntity<>("User not present", HttpStatus.NOT_FOUND);
            }

            Post post=new Post();
            post.setTitle(postDTO.getTitle());
            post.setContent(postDTO.getContent());
            post.setAuthor(author);

            postRepo.save(post);

            PostResponse postResponse = new PostResponse(
                    post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    loggedInUsername,
                    post.getUpdatedAt()
            );
            return new ResponseEntity<>(postResponse, HttpStatus.CREATED);
        }
        catch (Exception e) {
            return new ResponseEntity<>("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<?> getAllBlogs() {

        try{
            List<Post> posts=postRepo.findAll();
            List<PostResponse> postResponses=new ArrayList<>();
            for(Post p: posts)
            {
                PostResponse pR=new PostResponse(
                        p.getId(),
                        p.getTitle(),
                        p.getContent(),
                        p.getAuthor().getUsername(),
                        p.getUpdatedAt()
                );

                postResponses.add(pR);
            }

            return new ResponseEntity<>(postResponses, HttpStatus.OK);
        }
        catch (Exception e)
        {
            return new ResponseEntity<>("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<?> getPostById(int id) {

        Optional<Post> postOptional = postRepo.findById(id);
        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Not processing", HttpStatus.BAD_REQUEST);
        }
        Post p = postOptional.get();

        PostResponse pR=new PostResponse(
                p.getId(),
                p.getTitle(),
                p.getContent(),
                p.getAuthor().getUsername(),
                p.getUpdatedAt()
        );

        return new ResponseEntity<>(pR,HttpStatus.ACCEPTED);
    }

    public ResponseEntity<?> updatePostById(int id, PostDTO postDTO) {

        Optional<Post> postOptional = postRepo.findById(id);
        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Not processing", HttpStatus.BAD_REQUEST);
        }
        Post p=postOptional.get();

        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!p.getAuthor().getUsername().equals(loggedInUsername)) {
            return new ResponseEntity<>("You are not the author of this post", HttpStatus.FORBIDDEN);
        }

        p.setTitle(postDTO.getTitle());
        p.setContent(postDTO.getContent());
        p.setUpdatedAt(LocalDateTime.now());

        postRepo.save(p);

        PostResponse pR=new PostResponse(
                p.getId(),
                p.getTitle(),
                p.getContent(),
                loggedInUsername,
                p.getUpdatedAt()
        );

        return new ResponseEntity<>(pR,HttpStatus.ACCEPTED);
    }

    public ResponseEntity<?> deletePostById(int id) {
        Optional<Post> postOptional = postRepo.findById(id);
        if (postOptional.isEmpty()) {
            return new ResponseEntity<>("Not processing", HttpStatus.BAD_REQUEST);
        }
        Post p=postOptional.get();

        String loggedInUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!p.getAuthor().getUsername().equals(loggedInUsername)) {
            return new ResponseEntity<>("You are not the author of this post", HttpStatus.FORBIDDEN);
        }

        postRepo.delete(p);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    public ResponseEntity<?> getPostsByUsername(String username) {
        try{
            Users author=usersRepo.findByUsername(username);
            if (author == null) {
                return new ResponseEntity<>("User not present", HttpStatus.NOT_FOUND);
            }
            List<Post> posts=postRepo.findByAuthor(author);
            List<PostResponse> postResponses=new ArrayList<>();
            for(Post p: posts)
            {
                PostResponse pR=new PostResponse(
                        p.getId(),
                        p.getTitle(),
                        p.getContent(),
                        p.getAuthor().getUsername(),
                        p.getUpdatedAt()
                );

                postResponses.add(pR);
            }

            return new ResponseEntity<>(postResponses, HttpStatus.OK);
        }
        catch (Exception e)
        {
            return new ResponseEntity<>("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
