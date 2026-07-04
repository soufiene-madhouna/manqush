package com.manqushcoin.manqush.entity;

public enum AssetType {
	EUROS("EUR"),
	DOLLARS("USD");
	private String type;
	AssetType(String type){
		this.type=type;
	}
	public String getType() {
		return this.type;
	}
}
