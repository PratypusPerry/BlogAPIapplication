package com.Pratyush.BlogAPIapp.Repo;

import com.Pratyush.BlogAPIapp.Model.Post;
import com.Pratyush.BlogAPIapp.Model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepo extends JpaRepository<Post,Integer> {

    public List<Post> findByAuthor(Users author);
}
