package com.anggastudio.sample.Fragment;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.nfc.tech.MifareClassic;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.Ndef;
import android.nfc.tech.NfcA;
import android.nfc.tech.NfcB;
import android.nfc.tech.NfcF;
import android.nfc.tech.NfcV;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.anggastudio.sample.Login;
import com.anggastudio.sample.NFCUtil;
import com.anggastudio.sample.R;
import com.anggastudio.sample.WebApiSVEN.Controllers.APIService;
import com.anggastudio.sample.WebApiSVEN.Metodos.ErrorConexionUtils;
import com.anggastudio.sample.WebApiSVEN.Metodos.MessageUtils;
import com.anggastudio.sample.WebApiSVEN.Models.ProcesarNFC;
import com.anggastudio.sample.WebApiSVEN.Models.ProcesarResponse;
import com.anggastudio.sample.WebApiSVEN.Parameters.GlobalInfo;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DasboardFragment extends Fragment implements NfcAdapter.ReaderCallback{

    private APIService mAPIService;
    private NFCUtil nfcUtil;

    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;
    private IntentFilter[] intentFilters;
    private String[][] techLists;

    TextView nombre_paradero, user_controlador, txtMensaje,controlador;

    CardView btn_Salir;

    Button  btncancelarsalida, btnsalir, buscarNFC;

    Dialog modalSalir;

    TextInputEditText input_NFC;

    TextInputLayout textNFC;

    LinearLayout campo_nfc;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        nfcUtil               =  new NFCUtil(getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dasboard, container, false);

        mAPIService = GlobalInfo.getAPIService();

        nombre_paradero  = view.findViewById(R.id.nombre_paradero);
        user_controlador = view.findViewById(R.id.user_controlador);
        controlador      = view.findViewById(R.id.controlador);
        txtMensaje       = view.findViewById(R.id.txtMensaje);
        campo_nfc        = view.findViewById(R.id.campo_nfc);
        btn_Salir        = view.findViewById(R.id.btnSalir);
        buscarNFC        = view.findViewById(R.id.buscarNFC);
        input_NFC        = view.findViewById(R.id.input_NFC);
        textNFC          = view.findViewById(R.id.textNFC);

        controlador.setText("Controlador " + GlobalInfo.getNameControlador);
        nombre_paradero.setText("Paradero: " + GlobalInfo.getNameParadero);
        user_controlador.setText("Usuario: " + GlobalInfo.getNameUsuario);

        campo_nfc.setVisibility(View.GONE);

      //  input_NFC.setKeyListener(null);
        insertNFC();

       if (input_NFC.getTag() != null) {
            input_NFC.removeTextChangedListener((TextWatcher) input_NFC.getTag());
        }

        input_NFC.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 16) {
                    String nfcCode = s.toString();

                    procesarNFC(
                            nfcCode,
                            GlobalInfo.getIDControlador
                    );

                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        buscarNFC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String codigoNFC = input_NFC.getText().toString().trim();

                if(codigoNFC.isEmpty()){
                    textNFC.setError("Ingrese código NFC");
                    return;
                }

                procesarNFC(
                        codigoNFC,
                        GlobalInfo.getIDControlador
                );
            }
        });
        /**
         * @MODAL:MostrarModalSalir
         * */
        modalSalir = new Dialog(getContext());
        modalSalir.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        modalSalir.setContentView(R.layout.fragment_salir);
        modalSalir.setCancelable(false);

        btn_Salir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                modalSalir.show();

                btncancelarsalida = modalSalir.findViewById(R.id.btncancelarsalida);
                btnsalir = modalSalir.findViewById(R.id.btnsalir);

                btncancelarsalida.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        modalSalir.dismiss();
                    }
                });

                btnsalir.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        try {

                            Intent intent = new Intent(getContext(), Login.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            intent.putExtra("mensaje_exito", "SE CERRO SESIÓN.");
                            startActivity(intent);
                        } catch (Throwable e) {
                            e.printStackTrace();
                        }

                    }
                });

            }
        });


        return view;
    }

    /**
     * @OBTENER:LectorEtiquetaNFC
     */
    private void  insertNFC(){
        nfcAdapter = NfcAdapter.getDefaultAdapter(getContext());

        Intent intent = new Intent(getContext(), getActivity().getClass());
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        pendingIntent = PendingIntent.getBroadcast(getContext(), 0, intent, PendingIntent.FLAG_IMMUTABLE);

        IntentFilter tagIntentFilter = new IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED);
        intentFilters = new IntentFilter[]{tagIntentFilter};
        techLists = new String[][]{new String[]{NfcA.class.getName(), NfcB.class.getName(),
                NfcF.class.getName(), NfcV.class.getName(), IsoDep.class.getName(),
                MifareClassic.class.getName(), MifareUltralight.class.getName(),
                Ndef.class.getName()}};
    }

    private void procesarNFC(String codigoNFC, int idControlador){

        ProcesarNFC procesarNFC =
                new ProcesarNFC(codigoNFC, idControlador);

        Call<ProcesarResponse> call =
                mAPIService.procesarNFC(procesarNFC);

        call.enqueue(new Callback<ProcesarResponse>() {

            @Override
            public void onResponse(
                    Call<ProcesarResponse> call,
                    Response<ProcesarResponse> response) {

                if(!response.isSuccessful()){
                    MessageUtils.mostrarMensaje(
                            txtMensaje,
                            "Error del servidor Login (" + response.code() + ")",
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                    return;
                }

                ProcesarResponse result = response.body();

                if(result == null){
                    MessageUtils.mostrarMensaje(
                            txtMensaje,
                            "No se pudo registrar la venta. Intente nuevamente.",
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                    return;
                }

                if(result.isStatus()){

                    MessageUtils.mostrarMensaje(
                            txtMensaje,
                            result.getMessage(),
                            Color.parseColor("#0a3622"),
                            R.drawable.bg_success
                    );

                    input_NFC.setText("");

                }else{

                    MessageUtils.mostrarMensaje(
                            txtMensaje,
                            "Error inesperado:"+ result.getMessage(),
                            Color.parseColor("#58151c"),
                            R.drawable.bg_error
                    );
                }
            }

            @Override

            public void onFailure(Call<ProcesarResponse> call, Throwable t) {
                ErrorConexionUtils.manejarErrorConexion(t, "nfc",txtMensaje);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        nfcUtil.onResume();

        if (nfcAdapter != null) {
            nfcAdapter.enableReaderMode(getActivity(), this,
                    NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_NFC_B |
                            NfcAdapter.FLAG_READER_NFC_F | NfcAdapter.FLAG_READER_NFC_V, null);
            return;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        nfcUtil.onPause();
    }

    @Override
    public void onTagDiscovered(Tag tag) {
        String nfcTag = ByteArrayToHexString(tag.getId());
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                input_NFC.setText(nfcTag);
            }
        });
    }

    private String ByteArrayToHexString(byte[] byteArray) {

        StringBuilder sb = new StringBuilder(byteArray.length * 2);

        for (byte b : byteArray) {
            sb.append(String.format("%02X", b));
        }

        return sb.toString();
    }
}