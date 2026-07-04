package com.manqushcoin.manqush.dto.request;

import lombok.Data;

@Data
public class ReserveRequest {
    private String assetType;
    private double amount;
    private float reserveRatio;
}