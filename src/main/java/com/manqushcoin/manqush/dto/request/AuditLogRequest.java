package com.manqushcoin.manqush.dto.request;

import com.manqushcoin.manqush.entity.TypeAction;

import lombok.Data;

@Data
public class AuditLogRequest {
    private Long userId;
    private TypeAction action;
    private String details;
}