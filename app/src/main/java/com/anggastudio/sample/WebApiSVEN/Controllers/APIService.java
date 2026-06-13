package com.anggastudio.sample.WebApiSVEN.Controllers;
import com.anggastudio.sample.WebApiSVEN.Models.LoginResponse;
import com.anggastudio.sample.WebApiSVEN.Models.ProcesarNFC;
import com.anggastudio.sample.WebApiSVEN.Models.ProcesarResponse;
import com.anggastudio.sample.WebApiSVEN.Models.Users;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface APIService {

        @POST("usuario/login.php")
        Call<LoginResponse> postUsersLogin(@Body Users users);

        @POST("nfc/procesar.php")
        Call<ProcesarResponse> procesarNFC(@Body ProcesarNFC request);
}
