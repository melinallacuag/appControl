package com.anggastudio.sample.WebApiSVEN.Models;

public class ProcesarNFC {

    private String codigo_nfc;
    private int id_controlador;

    public ProcesarNFC(String codigo_nfc, int id_controlador) {
        this.codigo_nfc = codigo_nfc;
        this.id_controlador = id_controlador;
    }
}