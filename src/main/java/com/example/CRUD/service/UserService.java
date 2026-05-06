package com.example.CRUD.service;

import com.example.CRUD.dtos.requests.LoginRequestDto;
import com.example.CRUD.dtos.requests.RegisterRequestDto;
import com.example.CRUD.dtos.response.LoginResponseDto;
import com.example.CRUD.dtos.response.RegisterResponseDto;
import com.example.CRUD.dtos.response.UserResponseDto;
import com.example.CRUD.entities.User;
import com.example.CRUD.enums.Role;
import com.example.CRUD.exceptionHandler.EmailAlreadyExistsException;
import com.example.CRUD.exceptionHandler.ForbiddenException;
import com.example.CRUD.exceptionHandler.InvalidPasswordException;
import com.example.CRUD.exceptionHandler.UserNotFoundException;
import com.example.CRUD.repository.UserRepository;
import com.example.CRUD.server.JwtServerClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final JwtServerClient jwtServerClient;

    public RegisterResponseDto register(RegisterRequestDto register) {
        if(userRepository.existsByEmail(register.getEmail())){
            throw new EmailAlreadyExistsException("Email already exists");
        }
        User saved = userRepository.save(
                User.builder()
                        .firstName(register.getFirstName())
                        .lastName(register.getLastName())
                        .email(register.getEmail())
                        .password(register.getPassword())
                        .role(Role.USER)
                        .build()
        );
        return RegisterResponseDto.builder()
                .success(true)
                .code("201")
                .message("New User Registered Successfully")
                .email(saved.getEmail())
                .role(saved.getRole())
                .build();
    }

    public LoginResponseDto login(LoginRequestDto login) {
        User user = userRepository.findByEmail(login.getEmail()).orElseThrow(()->new UserNotFoundException(login.getEmail()));

        if(!user.getPassword().equals(login.getPassword())){
            throw new InvalidPasswordException("Invalid Password");
        }

        JwtServerClient.TokenResult tokenResult = jwtServerClient.generateToken(user.getEmail(), user.getPassword(), user.getRole().name());
        return LoginResponseDto.builder()
                .success(true)
                .message("Logged in successfully")
                .email(user.getEmail())
                .token(tokenResult.token())
                .expiresInMs(tokenResult.expiresInMs())
                .build();
    }

    public UserResponseDto getUserProfile() {
        String email = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException(email));

        if (user.getRole() != Role.USER) {
            throw new ForbiddenException("Access denied. This endpoint is for users only.");
        }

        return new UserResponseDto(true, "Your profile fetched successfully", Collections.singletonList(user));
    }
}
