package com.aci.agendacultural;

import android.os.Bundle;
import android.content.Intent;
import android.util.Log;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Usuario;

import java.util.HashMap;
import java.util.Map;

import android.content.SharedPreferences;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    //variables necesarias para la llamada
    private EditText email;
    private EditText userName;
    private EditText contrasenya;
    private Button iniciarSesion;
    private Button crearCuenta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        //llamada a los botones
        email = findViewById(R.id.inicio_email);
        contrasenya = findViewById(R.id.inicio_contrasena);
        iniciarSesion = findViewById(R.id.boton_inicioses);
        crearCuenta = findViewById(R.id.boton_crearcuenta);

        iniciarSesion.setOnClickListener(v -> iniciarSesion());
        crearCuenta.setOnClickListener(v -> crearCuenta());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // metodo crearCuenta
    private void crearCuenta() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Crear cuenta");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText nombreU = new EditText(this);
        nombreU.setHint("Nombre de usuario");

        EditText emailU = new EditText(this);
        emailU.setHint("Correo electrónico");

        EditText contrasenyaU = new EditText(this);
        contrasenyaU.setHint("Nueva contraseña");
        contrasenyaU.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        layout.addView(nombreU);
        layout.addView(emailU);
        layout.addView(contrasenyaU);

        builder.setView(layout);

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.setPositiveButton("Crear cuenta", (dialog, which) -> {

            String nombre = nombreU.getText().toString().trim();
            String correo = emailU.getText().toString().trim();
            String password = contrasenyaU.getText().toString();

            // que no haya ningún campo vacío
            if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            Usuario nuevoUsuario = new Usuario();

            nuevoUsuario.setUserName(nombre);
            nuevoUsuario.setEmail(correo);
            nuevoUsuario.setContrasenyaHash(password);

            RetrofitClient retrofitClient = new RetrofitClient(this);
            ApiService apiService = retrofitClient.getApi();

            apiService.createUsuario(nuevoUsuario).enqueue(new Callback<Usuario>() {
                @Override
                public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Cuenta creada correctamente. Ahora, por favor, incia sesión", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 409) {
                        Toast.makeText(LoginActivity.this, "El email proporcionado ya está registrado", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "No se ha podido crear la cuenta", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Usuario> call, Throwable throwable) {
                    Toast.makeText(LoginActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
            });

        });
        builder.show();
    }

    // metodo iniciarSesion
    private void iniciarSesion() {
        String emailIntroducido = email.getText().toString().trim();
        String password = contrasenya.getText().toString();

        Map<String, String> datos = new HashMap<>();
        datos.put("email", emailIntroducido);
        datos.put("contrasenyaEscrita", password);

        //conectar con retrofit api
        RetrofitClient retrofitClient = new RetrofitClient(this);
        ApiService api = retrofitClient.getApi();

        Call<Map<String, Object>> llamada = api.checkUser(datos);

        // enviar llamada
        llamada.enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    // recupera userId y token
                    int userId = ((Number) response.body().get("userId")).intValue();
                    String token = (String) response.body().get("token");

                    // guarda el usuario que ha entrado
                    SharedPreferences preferencias = getSharedPreferences("sesion", MODE_PRIVATE);
                    preferencias.edit().putInt("userId", userId).putString("token", token).apply();

                    // abrir la app
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                } else if (response.code() == 401) {

                    Toast.makeText(LoginActivity.this,
                            "Datos incorrectos",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e("LOGIN", "Error de conexión", t);

                Toast.makeText(LoginActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}