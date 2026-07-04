package com.manqushcoin.manqush.common;

public enum ResponseCode {
    SUCCESS(200, "Success"),
    ERROR(500, "Error");

    private final int code;
    private final String desc;

    ResponseCode(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}