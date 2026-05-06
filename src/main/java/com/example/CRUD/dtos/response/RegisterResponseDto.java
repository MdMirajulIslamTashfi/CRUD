package com.example.CRUD.dtos.response;

import com.example.CRUD.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponseDto {
    private boolean success;
    private String code;
    private String message;
    private String email;
    private Role role;
}
