package com.aci.agendacultural;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;

import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PerfilFragment extends Fragment {

    private TextView nombreUsuario;
    private TextView emailUsuario;
    private ApiService apiService;
    private Button cambiarContrasenya;
    private Button eliminarCuenta;

    public PerfilFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_perfil, container, false);

        // recuperar vistas de texto a rellenar
        nombreUsuario = vista.findViewById(R.id.nombre_usuario);
        emailUsuario = vista.findViewById(R.id.email_usuario);

        // recuperar el userId del usuario que ha iniciado sesión en login
        SharedPreferences preferencias = requireContext()
                .getSharedPreferences("sesion", Context.MODE_PRIVATE);

        int userId = preferencias.getInt("userId", -1);

        if (userId != -1) {
            // cargar retrofit
            RetrofitClient retrofitClient = new RetrofitClient(requireContext());
            apiService = retrofitClient.getApi();

            apiService.findUsuarioById(userId).enqueue(new Callback<Map<String, Object>>() {
                // cargar los datos de usuario sin la contraseña
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        nombreUsuario.setText((String) response.body().get("userName"));
                        emailUsuario.setText((String) response.body().get("email"));
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable throwable) {
                    throwable.printStackTrace();
                }
            });
        }
        return vista;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cambiarContrasenya = view.findViewById(R.id.cambiar_contrasenia);
        eliminarCuenta = view.findViewById(R.id.eliminar_cuenta);

        cambiarContrasenya.setOnClickListener(v -> cambiarContrasenya());
        eliminarCuenta.setOnClickListener(v -> eliminarCuenta());
    }

    private void cambiarContrasenya() {

        // añado un alert dialog creado desde Java para el menú de cambiar contraseña
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Cambiar contraseña");

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText contrasenyaActual = new EditText(requireContext());
        contrasenyaActual.setHint("Contraseña actual");
        contrasenyaActual.setInputType( // para que al escribirla no se vea
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        EditText nuevaContrasenya = new EditText(requireContext());
        nuevaContrasenya.setHint("Nueva contraseña");
        nuevaContrasenya.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );


        layout.addView(contrasenyaActual);
        layout.addView(nuevaContrasenya);


        builder.setView(layout);

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.setPositiveButton("Confirmar cambio de contraseña", (dialog, which) -> {
            String cActual = contrasenyaActual.getText().toString();
            String nueva = nuevaContrasenya.getText().toString();

            if (cActual.isEmpty() || nueva.isEmpty()) {
                Toast.makeText(requireContext(), "Introduce todos los datos, por favor", Toast.LENGTH_SHORT).show();
                return;
            }

            // recuperamos los datos y los almacenamos en un Map
            SharedPreferences preferences = requireContext().getSharedPreferences("sesion", Context.MODE_PRIVATE);
            int userId = preferences.getInt("userId", -1);

            Map<String, String> datos = new HashMap<>();
            datos.put("contrasenyaActual", cActual);
            datos.put("nuevaContrasenya", nueva);

            // llamada al endpoint
            apiService.changePassword(userId, datos).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(requireContext(), "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "No se ha podido actualizar la contrasela", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                    Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                }

            });
        });
        builder.show();
    }

    private void eliminarCuenta() {

        SharedPreferences preferencias = requireContext()
                .getSharedPreferences("sesion", Context.MODE_PRIVATE);

        int userId = preferencias.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(requireContext(), "No se ha encontrado la sesión", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.deleteUsuario(userId).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Cuenta eliminada correctamente", Toast.LENGTH_SHORT).show();

                    preferencias.edit().clear().apply();

                    // una vez eliminada la cuenta se vuelve a login
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(requireContext(), "Error al eliminar la cuenta", Toast.LENGTH_SHORT).show();
            }
        });
    }
}