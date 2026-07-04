package com.manqushcoin.manqush.dto.request;

import com.manqushcoin.manqush.entity.User;

import lombok.Data;

@Data
public class AccountRequest {
	  private Long  userId;
	  private double balance;
	  private double frozenAmount;
}