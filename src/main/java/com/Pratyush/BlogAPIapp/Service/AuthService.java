package com.Pratyush.BlogAPIapp.Service;

import com.Pratyush.BlogAPIapp.DTO.AuthResponse;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {


    private final UsersRepo repo;
    private final AuthenticationManager authManager;
    private final JWTService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;


    public AuthService(UsersRepo repo,
                       AuthenticationManager authManager,
                       JWTService jwtService,
                       BCryptPasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<?> register(Users users) {
        ResponseEntity<?> s=null;

        if(repo.findByUsername(users.getUsername())==null)
        {
            String rawPassword= users.getPassword();
            users.setPassword(passwordEncoder.encode(users.getPassword()));
            repo.save(users);

            s=login(users.getUsername(), rawPassword);

            return new ResponseEntity<>(s.getBody(), HttpStatus.CREATED);
        }
        else {
            return new ResponseEntity<>(new AuthResponse(users.getUsername(),"Username already exists"), HttpStatus.CONFLICT);
        }
    }

    public ResponseEntity<?> login(String username, String password)
    {
        Authentication auth=authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );

        if(auth.isAuthenticated())
            return new ResponseEntity<>(new AuthResponse(username,jwtService.generateToken(username)),
                    HttpStatus.OK);

        return new ResponseEntity<>(new AuthResponse(username,"Failed to login"),HttpStatus.FORBIDDEN);
    }


}
