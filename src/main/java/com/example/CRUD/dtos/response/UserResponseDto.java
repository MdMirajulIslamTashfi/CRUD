package com.example.CRUD.dtos.response;

import com.example.CRUD.entities.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    private Boolean success;
    private String message;
    private List<User> user;
}
