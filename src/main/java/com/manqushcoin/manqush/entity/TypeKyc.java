package com.manqushcoin.manqush.entity;

public enum TypeKyc {
	    PENDING("PENDING"),
	    APPROVED("APPROVED"),
	    REJECTED("REJECTED"),
	    IN_PROGRESS("IN_PROGRESS"),
	    REQUIRED("REQUIRED"),
	    EXPIRED("EXPIRED"),
	    UNDER_REVIEW("UNDER_REVIEW");
	private String type;
	TypeKyc(String type){
		this.type=type;
	}
	
	public String getTypeKyc() {
		return this.type;
	}
}
