package com.maintenance.resident.controller;

import com.maintenance.resident.entity.User;
import com.maintenance.resident.service.UserService;
import org.springframework.web.bind.annotation.*;
import com.maintenance.resident.dto.UserResponseDTO;
import jakarta.validation.Valid;
import com.maintenance.resident.dto.LoginRequestDTO;
import com.maintenance.resident.dto.LoginResponseDTO;


@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponseDTO registerUser(@Valid @RequestBody User user) {
        return userService.registerUser(user);
    }
    @PostMapping("/login")
    public LoginResponseDTO loginUser(@RequestBody LoginRequestDTO request) {
        return userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );
    }
}
