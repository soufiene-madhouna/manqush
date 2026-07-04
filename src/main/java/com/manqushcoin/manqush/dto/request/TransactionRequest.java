package com.manqushcoin.manqush.dto.request;

import lombok.Data;

@Data
public class TransactionRequest {
    private Long fromUserId;
    private Long toUserId;
    private double amount;
    private String type;
}