package com.aci.agendacultural.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import okhttp3.OkHttpClient;
import okhttp3.Request;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// clase que se encarga de instanciar retrofit que hará posible las peticiones desde los demás Fragments (=retrofit obtiene los datos del servidor)
public class RetrofitClient { //se crea un objeto retrofit para poder construir la HTTP request call

    private static final String BASE_URL= "http://10.0.2.2:8080/";

    private final Retrofit retrofit;

    public RetrofitClient(Context context) {

        // interceptor okhttp para añadir el jwt
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
            Request original = chain.request();

            // se recupera el token
            SharedPreferences preferences = context.getApplicationContext().getSharedPreferences("sesion", Context.MODE_PRIVATE);

            String token = preferences.getString("token", null);

            Request.Builder requestBuilder = original.newBuilder();

            // si existe un token, se añade a la petición
            if (token != null && !token.isEmpty()) {
                requestBuilder.header("Authorization", "Bearer " + token);
            } return chain.proceed(requestBuilder.build());
        })
        .build();

        // se configura retrofit
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public ApiService getApi() {
        return retrofit.create(ApiService.class); //para usar las anotaciones (GET, POST, DELETE etc) escritas en ApiService
    }
}