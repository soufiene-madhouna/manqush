package com.manqushcoin.manqush.dto.response;

import java.util.Date;

import lombok.Data;

@Data
public class AccountResponse {
	private Long id;
    private Long userId;
    private String username;
    private double balance;
    private double frozenAmount;
    private double lastTransaction;
    private String number;
    private Date createdAt;
}