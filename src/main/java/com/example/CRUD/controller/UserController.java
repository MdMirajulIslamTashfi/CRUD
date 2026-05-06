package com.example.CRUD.controller;

import com.example.CRUD.dtos.requests.LoginRequestDto;
import com.example.CRUD.dtos.requests.RegisterRequestDto;
import com.example.CRUD.dtos.response.LoginResponseDto;
import com.example.CRUD.dtos.response.RegisterResponseDto;
import com.example.CRUD.dtos.response.UserResponseDto;
import com.example.CRUD.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/register")
    public RegisterResponseDto register(@ModelAttribute RegisterRequestDto register) {
        return userService.register(register);
    }

    @PostMapping("/login")
    public LoginResponseDto login(@ModelAttribute LoginRequestDto login) {
        return userService.login(login);
    }

    @GetMapping("/user-profile")
    public UserResponseDto getUserProfile() {
        return userService.getUserProfile();
    }
}
