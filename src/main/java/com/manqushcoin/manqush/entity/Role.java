package com.manqushcoin.manqush.entity;

public enum Role {
	ROLE_USER("ROLE_USER"),
	ROLE_MODERATOR("ROLE_MODERATOR"),
	ROLE_ADMIN("ROLE_ADMIN");
	private String role;
	Role(String role){
		this.role=role;
	}
	public String getRole() {
		return this.role;
	}
}
