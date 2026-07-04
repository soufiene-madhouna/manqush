package com.manqushcoin.manqush.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true) // Ignorer les champs inconnus comme "roles"
public class UserLoginRequest {
    private String username;
    private String password;
    private String email;
    // Getters & Setters obligatoires pour Jackson
}