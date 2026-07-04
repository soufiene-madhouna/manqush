package com.manqushcoin.manqush.dto.request;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequest {
	@NotBlank
    private String username;
	@Email
    private String email;
    @Size(min = 6)
    private String password;
    private List<String> roles;
}