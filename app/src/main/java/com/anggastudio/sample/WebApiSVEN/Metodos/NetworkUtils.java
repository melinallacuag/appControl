package com.anggastudio.sample.WebApiSVEN.Metodos;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public class NetworkUtils {

    public static boolean hayInternetReal(Context context){

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if(cm == null) return false;

        Network network = cm.getActiveNetwork();
        if(network == null) return false;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);

        if(capabilities == null) return false;

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    public static boolean conexionLenta(Context context){

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if(cm == null) return true;

        Network network = cm.getActiveNetwork();
        if(network == null) return true;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);

        if(capabilities == null) return true;

        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
    }
}
