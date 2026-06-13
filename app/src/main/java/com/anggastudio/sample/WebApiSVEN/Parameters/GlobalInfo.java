package com.anggastudio.sample.WebApiSVEN.Parameters;
import static com.anggastudio.sample.WebApiSVEN.Parameters.RetrofitClient.getClient;
import com.anggastudio.sample.WebApiSVEN.Controllers.APIService;


import java.util.List;

public class GlobalInfo {

    public static Integer getIDControlador;
    public static String getNameControlador;

    public static String getNameParadero;
    public static String getNameUsuario;

    public static final String BASE_URL = "http://192.168.18.12:8080/sistema_control/";

    public static APIService getAPIService() {
        return getClient(BASE_URL).create(APIService.class);
    }
}
