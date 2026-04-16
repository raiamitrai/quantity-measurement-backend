package com.app.quantitymeasurement.controller;

import com.app.quantitymeasurement.dto.LoginDTO;
import com.app.quantitymeasurement.dto.SignupDTO;
import com.app.quantitymeasurement.mapper.UserMapper;
import com.app.quantitymeasurement.model.User;
import com.app.quantitymeasurement.security.JwtUtil;
import com.app.quantitymeasurement.security.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final UserMapper userMapper;

    public AuthController(JwtUtil jwtUtil, UserService userService, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    //  Signup
    @PostMapping("/signup")
    public String signup(@RequestBody SignupDTO dto) {

        User user = userMapper.toEntity(dto);
        userService.register(user);

        return "User Registered";
    }

    // ✅ Login
    @PostMapping("/login")
    public String login(@RequestBody LoginDTO dto) {

        userService.login(dto.getUsername(), dto.getPassword());

        return jwtUtil.generateToken(dto.getUsername());
    }
}