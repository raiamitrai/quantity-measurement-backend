package com.app.quantitymeasurement.mapper;

import com.app.quantitymeasurement.dto.SignupDTO;
import com.app.quantitymeasurement.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(SignupDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        return user;
    }
}
