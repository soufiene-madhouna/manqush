package com.manqushcoin.manqush.controller;

import lombok.Data;

@Data
public class TransactionRequest {
    private Long fromAccountId;  // optionnel pour un dépôt
    private Long toAccountId;    // optionnel pour un retrait
    private Double amount;
    private String type;         // "DEPOSIT", "WITHDRAW", "TRANSFER"
}