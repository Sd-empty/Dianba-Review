package com.example.springboot101.controller;

public class Response {

    private int code;
    private String msg;
    private String token;  // 用于登录成功时返回
    private Object data;   // 添加通用数据字段，可以存储任何类型的数据

    public Response(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Response(int code, String msg, String token) {
        this.code = code;
        this.msg = msg;
        this.token = token;
    }
    
    // 添加支持通用数据类型的构造函数
    public Response(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // Getter & Setter...
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
    
    // 添加data字段的getter和setter
    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
