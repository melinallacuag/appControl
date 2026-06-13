package com.anggastudio.sample.WebApiSVEN.Models;

public class ProcesarResponse {

    private boolean status;
    private String message;
    private Data data;

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Data getData() {
        return data;
    }

    public class Data {
        private String tipo;
        private int id_registro;

        public String getTipo() {
            return tipo;
        }

        public int getId_registro() {
            return id_registro;
        }
    }
}