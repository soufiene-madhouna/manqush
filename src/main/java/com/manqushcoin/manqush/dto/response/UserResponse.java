package com.manqushcoin.manqush.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private Boolean active;
    private LocalDateTime createdAt;
    private String kycStatus;
}