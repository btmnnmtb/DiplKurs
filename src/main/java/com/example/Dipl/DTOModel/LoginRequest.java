package com.example.Dipl.DTOModel;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}