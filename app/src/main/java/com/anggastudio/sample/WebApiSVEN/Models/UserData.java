package com.anggastudio.sample.WebApiSVEN.Models;

public class UserData {

    private int id_usuario;
    private String nombre;
    private String usuario;
    private int id_rol;
    private String rol;
    private int id_controlador;
    private String controlador;
    private String tipo;
    private int id_paradero;
    private String paradero;

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public int getId_controlador() {
        return id_controlador;
    }

    public String getControlador() {
        return controlador;
    }

    public String getTipo() {
        return tipo;
    }

    public int getId_paradero() {
        return id_paradero;
    }

    public String getParadero() {
        return paradero;
    }
}