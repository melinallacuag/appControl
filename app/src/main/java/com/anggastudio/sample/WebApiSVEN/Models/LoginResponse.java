package com.anggastudio.sample.WebApiSVEN.Models;

public class LoginResponse {

    private boolean status;
    private String message;
    private UserData data;

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public UserData getData() {
        return data;
    }
}
