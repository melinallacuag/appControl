package com.anggastudio.sample;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import com.anggastudio.sample.WebApiSVEN.Controllers.APIService;
import com.anggastudio.sample.WebApiSVEN.Metodos.ErrorConexionUtils;
import com.anggastudio.sample.WebApiSVEN.Metodos.MessageUtils;
import com.anggastudio.sample.WebApiSVEN.Metodos.NetworkUtils;
import com.anggastudio.sample.WebApiSVEN.Models.LoginResponse;
import com.anggastudio.sample.WebApiSVEN.Models.Users;
import com.anggastudio.sample.WebApiSVEN.Parameters.GlobalInfo;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends AppCompatActivity{

    private APIService mAPIService;
    private NFCUtil nfcUtil;

    ImageButton btnConfigurarPrecios;

    TextInputEditText inputUsuario, inputContraseña;

    TextInputLayout alertuser,alertpassword;

    TextView txtMensajeLogin,txtMensajeAlert;

    String usuarioUser,contraseñaUser,mensaje;

    Button btnIngresarLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAPIService             = GlobalInfo.getAPIService();

        nfcUtil                 = new NFCUtil(this);

        btnIngresarLogin        = findViewById(R.id.btnlogin);

        inputUsuario            = findViewById(R.id.usuario);
        inputContraseña         = findViewById(R.id.contraseña);

        alertuser               = findViewById(R.id.textusuario);
        alertpassword           = findViewById(R.id.textcontraseña);


        txtMensajeLogin         = findViewById(R.id.txtMensajeLogin);
        txtMensajeAlert         = findViewById(R.id.txtMensajeAlert);

        mensaje                 = getIntent().getStringExtra("mensaje_exito");


        /**
         * @MENSAJE:CierreSesion
         */
        if (mensaje != null) {
            MessageUtils.mostrarMensaje(
                    txtMensajeLogin,
                    mensaje,
                    Color.parseColor("#0a3622"),
                    R.drawable.bg_success
            );
        }

        /**
         * @INGRESAR:Login
         */
        btnIngresarLogin.setEnabled(true);

        TextWatcher campoVacioWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (inputUsuario.hasFocus()) {
                    alertuser.setError(s.toString().trim().isEmpty() ? "El campo usuario es obligatorio." : null);
                    return;
                }else{
                    alertuser.setError(null);
                    alertuser.setErrorEnabled(false);
                }

                if (inputContraseña.hasFocus()) {
                    alertpassword.setError(s.toString().trim().isEmpty() ? "El campo contraseña es obligatorio." : null);
                    return;
                }else{
                    alertpassword.setError(null);
                    alertpassword.setErrorEnabled(false);
                }
            }

            @Override public void afterTextChanged(Editable s) {}
        };

        inputUsuario.addTextChangedListener(campoVacioWatcher);
        inputContraseña.addTextChangedListener(campoVacioWatcher);

        btnIngresarLogin.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                try {

                    if (!validarCampos()) return;

                    findUsersLogin(usuarioUser,contraseñaUser);

                }catch (Exception ex){
                    MessageUtils.mostrarMensaje(
                            txtMensajeLogin,
                            "Error inesperado:"+ ex.getMessage(),
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                }

            }
        });
    }

    /**
     * @VALIDACION:Login
     */
    private boolean validarCampos() {
        boolean valido = true;

        usuarioUser    = inputUsuario.getText().toString();
        contraseñaUser = inputContraseña.getText().toString();

        if(usuarioUser.isEmpty()){
            alertuser.setError("El campo usuario es obligatorio.");
            valido = false;
        }

        if(contraseñaUser.isEmpty()){
            alertpassword.setError("El campo contraseña es obligatorio.");
            valido = false;
        }

        return valido;
    }

    private void findUsersLogin(String usuario, String password){

        final Users users = new Users(usuario, password);

        Call<LoginResponse> call = mAPIService.postUsersLogin(users);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                if(!response.isSuccessful()){
                    MessageUtils.mostrarMensaje(
                            txtMensajeLogin,
                            "Error del servidor Login (" + response.code() + ")",
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                    return;
                }

                LoginResponse result = response.body();

                if (result == null) {
                    MessageUtils.mostrarMensaje(
                            txtMensajeLogin,
                            "No se pudo registrar la venta. Intente nuevamente.",
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                    return;
                }

                if(result.isStatus()){
                    Intent intent = new Intent(Login.this, Menu.class);

                    intent.putExtra(
                            "usuario",
                            result.getData().getNombre()
                    );

                    intent.putExtra(
                            "rol",
                            result.getData().getRol()
                    );

                    intent.putExtra(
                            "id_controlador",
                            result.getData().getId_controlador()

                    );
                    intent.putExtra(
                            "controlador",
                            result.getData().getControlador()
                    );


                    intent.putExtra("id_paradero",
                            result.getData().getId_paradero()
                    );

                    intent.putExtra("paradero",
                            result.getData().getParadero()
                    );

                    GlobalInfo.getNameParadero = result.getData().getParadero();
                    GlobalInfo.getNameControlador = result.getData().getControlador();
                    GlobalInfo.getIDControlador = result.getData().getId_controlador();
                    GlobalInfo.getNameUsuario = result.getData().getNombre();

                    startActivity(intent);
                    finish();

                }else{
                    MessageUtils.mostrarMensaje(
                            txtMensajeAlert,
                            "Error de conexión APICORE - RED - WIFI.",
                            Color.parseColor("#664d03"),
                            R.drawable.bg_warning
                    );

                }

            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                ErrorConexionUtils.manejarErrorConexion(t, "logins", txtMensajeLogin);
            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();
        nfcUtil.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        nfcUtil.onPause();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if(!NetworkUtils.hayInternetReal(this)){
            MessageUtils.mostrarMensaje(
                    txtMensajeAlert,
                    "Error de conexión APICORE - RED - WIFI.",
                    Color.parseColor("#664d03"),
                    R.drawable.bg_warning
            );
        }
    }

}