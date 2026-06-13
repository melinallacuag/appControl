package com.anggastudio.sample.WebApiSVEN.Models;

import com.google.gson.annotations.SerializedName;

public class Users {

    private String usuario;
    private String password;

    public Users(String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getPassword() {
        return password;
    }
}