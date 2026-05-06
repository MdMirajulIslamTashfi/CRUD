package com.example.CRUD.dtos.requests;

import com.example.CRUD.enums.Role;
import lombok.Data;

@Data
public class RegisterRequestDto {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Role role;
}
