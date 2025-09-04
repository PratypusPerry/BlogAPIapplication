package com.Pratyush.BlogAPIapp.Service;

import com.Pratyush.BlogAPIapp.Model.MyUserDetails;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {


    UsersRepo repo;

    public MyUserDetailsService(UsersRepo repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users users=repo.findByUsername(username);

        if(users==null)
            throw new  UsernameNotFoundException("You don't exist boy!! Register first...");

        return new MyUserDetails(users);
    }
}
