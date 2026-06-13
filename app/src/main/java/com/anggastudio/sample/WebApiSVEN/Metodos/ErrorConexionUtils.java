package com.anggastudio.sample.WebApiSVEN.Metodos;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import com.anggastudio.sample.R;

import java.util.LinkedList;
import java.util.Queue;

public class ErrorConexionUtils {

    private static Queue<String> colaMensajes = new LinkedList<>();
    private static boolean mostrandoMensaje = false;

    public static void manejarErrorConexion(
            Throwable t,
            String modulo,
            TextView txtMensaje
    ){

        String mensaje;

        if(t instanceof java.net.SocketTimeoutException){
            mensaje = "El servidor tarda en responder (" + modulo + ")";

        }else if(t instanceof java.net.ConnectException){
            mensaje = "No se pudo conectar al servidor (" + modulo + ")";

        }else if(t instanceof java.net.UnknownHostException){
            mensaje = "No hay conexión a internet (" + modulo + ")";

        }else if(t instanceof java.io.IOException){
            mensaje = "Problema de red (" + modulo + ")";

        }else{
            mensaje = "Error de conexión APICORE " + modulo;
        }

        // 🔥 Agregar a cola
        colaMensajes.add(mensaje);

        // Mostrar si no hay otro en pantalla
        if (!mostrandoMensaje) {
            mostrarSiguiente(txtMensaje);
        }
    }
    private static void mostrarSiguiente(TextView txtMensaje) {

        if (colaMensajes.isEmpty()) {
            mostrandoMensaje = false;
            return;
        }

        mostrandoMensaje = true;

        String mensaje = colaMensajes.poll();

        MessageUtils.mostrarMensaje(
                txtMensaje,
                mensaje,
                Color.parseColor("#664d03"),
                R.drawable.bg_warning
        );

        // ⏱ Mostrar por 2.5 segundos y luego el siguiente
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {

            txtMensaje.setVisibility(View.GONE); // ocultar

            // Mostrar siguiente
            mostrarSiguiente(txtMensaje);

        }, 2500);
    }
}

