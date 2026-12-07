package com.aci.agendacultural.api;

import com.aci.agendacultural.model.Eventos;
import com.aci.agendacultural.model.Favoritos;
import com.aci.agendacultural.model.Salas;
import com.aci.agendacultural.model.SalasFavoritas;
import com.aci.agendacultural.model.Usuario;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

// interfaz donde definir métodos que serán usados en las network transactions (los endpoints de la API)

public interface ApiService {

    //iniciar sesión
    @POST("api/usuario/login")
    Call<Map<String, Object>> checkUser(@Body Map<String, String> datos);

    // encontrar usuario por ID
    @GET("api/usuario/{userId}")
    Call<Map<String, Object>> findUsuarioById(@Path("userId") int userId);

    // cambiar contraseña
    @PUT("api/usuario/{userId}/contrasena")
    Call<ResponseBody> changePassword(@Path("userId") int userId, @Body Map<String, String> datos);

    // eliminar usuario
    @DELETE("api/usuario/{userId}")
    Call<Void> deleteUsuario(@Path("userId") int userId);

    // crear usuario
    @POST("api/usuario")
    Call<Usuario> createUsuario(@Body Usuario usuario);

    @GET("api/eventos")
    public Call<List<Eventos>> findAll();

    //encontrar evento por ID
    @GET("api/eventos/evento/{eventoId}")
    Call<Eventos> findById(@Path("eventoId") int eventoId);

    //filtrar eventos por categoría
    @GET("api/eventos/{categoria}")
    Call<List<Eventos>> findByCategoria(@Path("categoria") String categoria);

    @GET("api/salas/categoria/{categoria}")
    Call<List<Salas>> findSalasByCategoria(@Path("categoria") String categoria);

    //filtrar eventos por sala (para el Dialog de fichaSala)
    @GET("api/eventos/sala/{salaId}")
    Call<List<Eventos>> findBySala(@Path("salaId") int salaId);

    // filtrar eventos por fecha
    @GET("api/eventos/fecha/{fechaIntroducida}")
    Call<List<Eventos>> findByFecha(@Path("fechaIntroducida") String fecha);

    // filtrar por nombre (para las fichas) (al final por Id no porque las pelis tienen muchos registros de la misma peli)
    @GET("api/eventos/evento/{nombre}")
    Call<List<Eventos>> findByNombre(@Path("nombre") String nombre);

    // para recuperar los datos de las salas
    @GET("api/salas/{id}")
    Call<Salas> findSalaById(@Path("id") int id);

    // recupera salas favs
    @GET ("api/salas-favoritas/usuario/{usuarioId}")
    Call<List<SalasFavoritas>> getSalasFavoritas(@Path("usuarioId") int usuarioId);

    // añadir sala fav
    @POST ("api/salas-favoritas/usuario/{usuarioId}/sala")
    Call<SalasFavoritas> addSalaFavorita(@Path("usuarioId") int usuarioId, @Query("salaId") int salaId);

    // eliminar sala fav
    @DELETE("api/salas-favoritas/usuario/{usuarioId}/sala")
    Call<Void> deleteSalaFavorita(@Path("usuarioId") int usuarioId, @Query("salaId") int salaId);

    // consultar favoritos de un usuario
    @GET("api/favoritos/usuario/{usuarioId}")
    Call<List<Favoritos>> getFavoritos(@Path("usuarioId") int usuarioId);

    // añadir favorito
    @POST("api/favoritos/usuario/{usuarioId}/evento")
    Call<Favoritos> addFavorito(
            @Path("usuarioId") int usuarioId,
            @Query("nombre") String nombre
    );

    // eliminar favorito
    @DELETE("api/favoritos/usuario/{usuarioId}/evento")
    Call<Void> deleteFavorito(
            @Path("usuarioId") int usuarioId,
            @Query("nombre") String nombre
    );
}