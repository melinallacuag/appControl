package com.anggastudio.sample.WebApiSVEN.Metodos;

import android.view.View;
import android.widget.TextView;

public class MessageUtils {

    public static void mostrarMensajeLogin(TextView txtMensaje, String mensaje, int color, int fondo){

        txtMensaje.setVisibility(View.VISIBLE);
        txtMensaje.setText(mensaje);
        txtMensaje.setTextColor(color);
        txtMensaje.setBackgroundResource(fondo);

    }

    public static void mostrarMensaje(TextView txtMensaje, String mensaje, int color, int fondo){

        txtMensaje.setVisibility(View.VISIBLE);
        txtMensaje.setText(mensaje);
        txtMensaje.setTextColor(color);
        txtMensaje.setBackgroundResource(fondo);

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            txtMensaje.setVisibility(View.GONE);
            txtMensaje.setText("");
        }, 4000);
    }

}

