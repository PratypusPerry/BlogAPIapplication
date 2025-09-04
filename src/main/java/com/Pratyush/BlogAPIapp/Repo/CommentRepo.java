package com.Pratyush.BlogAPIapp.Repo;

import com.Pratyush.BlogAPIapp.Model.Comment;
import com.Pratyush.BlogAPIapp.Model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepo extends JpaRepository<Comment, Integer> {

    public List<Comment> findByPost(Post post);
}
