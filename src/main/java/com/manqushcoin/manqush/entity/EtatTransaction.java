package com.manqushcoin.manqush.entity;

public enum EtatTransaction {
	PENDING("pending"),
	SUCCESS("success"),
	FAILED("failed"),
	CANCELLED("cancelled");
	private String status;
	EtatTransaction (String status){
		this.status=status;
	}
	public String getStatus() {
		return this.status;
	}
}
