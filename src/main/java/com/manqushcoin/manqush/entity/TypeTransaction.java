package com.manqushcoin.manqush.entity;

public enum TypeTransaction {
	TypeTranfer("Transfer"),
	TypeDepot("Deposit"),
	TypeRetrait("Withdrawal");
	private String type;
	TypeTransaction(String type){
		this.type=type;
	}
	public String getType() {
		return this.type;
	}
}
