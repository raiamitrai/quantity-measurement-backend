package com.app.quantitymeasurement.security;

import com.app.quantitymeasurement.model.User;
import com.app.quantitymeasurement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    //  Password encoder
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    //  REGISTER
    public void register(User user) {

        // null check
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            throw new RuntimeException("Invalid user data");
        }

        // user already exists
        if (repo.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("User already exists");
        }

        //  password encrypt
        user.setPassword(encoder.encode(user.getPassword()));

        repo.save(user);
    }

    //  LOGIN
    public void login(String username, String password) {

        // null check
        if (username == null || password == null) {
            throw new RuntimeException("Username or Password cannot be null");
        }

        User user = repo.findByUsername(username);

        // user not found
        if (user == null) {
            throw new RuntimeException("User does not exist");
        }

        //  password match (encrypted)
        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
    }
}