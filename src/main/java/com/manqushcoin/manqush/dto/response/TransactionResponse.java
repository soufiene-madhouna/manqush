package com.manqushcoin.manqush.dto.response;

import java.util.Date;

import com.manqushcoin.manqush.entity.Account;

import lombok.Data;

@Data
public class TransactionResponse {
    private Long id;
    private String type;
    private Double amount;
    private Date createdAt;
    private String status;
    private Long fromAccountId;
    private Long toAccountId;
}
