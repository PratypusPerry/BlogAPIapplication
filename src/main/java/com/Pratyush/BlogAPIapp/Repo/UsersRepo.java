package com.Pratyush.BlogAPIapp.Repo;

import com.Pratyush.BlogAPIapp.Model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsersRepo extends JpaRepository<Users, Integer> {

    public Users findByUsername(String username);
}
