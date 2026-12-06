package com.aci.agendacultural;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aci.agendacultural.adapter.HorariosAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;
import com.aci.agendacultural.model.Favoritos;
import com.aci.agendacultural.model.Salas;
import com.aci.agendacultural.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FichaEventoDialogFragment extends DialogFragment {

    public static final String TAG = "FichaEventoDialog";
    private static final String ARG_EVENTO_NOMBRE = "nombreEvento";

    private TextView tituloEvento;
    private TextView nombreSala;
    private TextView descripcionEvento;
    private TextView fechaFinal;
    private TextView fechaInicio;

    private HorariosAdapter adapter;
    private ArrayList<Eventos> recyclerHoras;

    private ImageButton botonCorazon;
    private int userId;
    private boolean esFavorito = false;
    private String nombreEvento;


    public static FichaEventoDialogFragment newInstance(String nombreEvento) {

        FichaEventoDialogFragment dialog = new FichaEventoDialogFragment();

        Bundle args = new Bundle();
        args.putString(ARG_EVENTO_NOMBRE, nombreEvento);

        dialog.setArguments(args);

        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View vista = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_dialog_eventos, null);

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(vista);

        nombreEvento = getArguments().getString(ARG_EVENTO_NOMBRE); // se recupera el evento
        SharedPreferences preferencias = requireContext()           // se recupera el usuario
                .getSharedPreferences("sesion", Context.MODE_PRIVATE);

        userId = preferencias.getInt("userId", -1);


        // ahora poblamos la ficha con los datos del evento
        tituloEvento = vista.findViewById(R.id.tituloEventoFicha);
        nombreSala = vista.findViewById(R.id.nombreSalaFichaEv);
        descripcionEvento = vista.findViewById(R.id.descripcionEvento);
        fechaFinal = vista.findViewById(R.id.fechaFinalEv);
        fechaInicio = vista.findViewById(R.id.diaEvento);
        botonCorazon = vista.findViewById(R.id.boton_corazon);

        botonCorazon.setOnClickListener(v -> guardarFavorito()); // preparo el botón
        consultarFavorito();

        tituloEvento.setText(nombreEvento); // asignamos el nombre al elemento título en el xml


        // como los horarios van dentro de un recyclerview hay que buscarlo por esa categoría y rellenarlo como cuando la lista de eventos en EventosFragment
        RecyclerView recyclerView = vista.findViewById(R.id.tablaHorariosDialogEv);
        recyclerHoras = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HorariosAdapter(recyclerHoras);
        recyclerView.setAdapter(adapter);

        // llamada a retrofit
        RetrofitClient retrofitClient = new RetrofitClient();
        ApiService apiService = retrofitClient.getApi();
        Call<List<Eventos>> llamada = apiService.findByNombre(nombreEvento);

        llamada.enqueue(new Callback<List<Eventos>>() {
            @Override
            public void onResponse(Call<List<Eventos>> call, Response<List<Eventos>> response) {

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {

                    // se registran los otros datos del evento
                    List<Eventos> eventos = response.body();

                    Eventos primerEvento = eventos.get(0); // solo uso el primer registro del evento con ese nombre xq en realidad por la cantidad de horas habrá más registros de ese nombreEvento

                    nombreSala.setText(primerEvento.getSala().getNombre());
                    descripcionEvento.setText(primerEvento.getDescripcion());

                    // como las fechas se muestran de forma distinta si son pelis o expos meto esta parte en un if
                    if (primerEvento.getFechaFinal() != null && !primerEvento.getFechaFinal().isEmpty()) {
                       fechaFinal.setText(primerEvento.getFechaFinal());
                       fechaInicio.setText(primerEvento.getFechaInicio());
                       recyclerView.setVisibility(View.GONE);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);

                        fechaInicio.setVisibility(View.GONE);
                        fechaFinal.setVisibility(View.GONE);
                        // y las horas mediante el recyclerview
                        recyclerHoras.clear();
                        recyclerHoras.addAll(response.body());

                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Eventos>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
        return dialog;
    }

    // creo el metodo para que el botón guarde en favoritos
    private void guardarFavorito() {

        RetrofitClient retrofitClient = new RetrofitClient();
        ApiService apiService = retrofitClient.getApi();

        if (!esFavorito) {

            // añadir a favoritos
            Call<Favoritos> llamada = apiService.addFavorito(userId, nombreEvento);

            llamada.enqueue(new Callback<Favoritos>() {
                @Override
                public void onResponse(Call<Favoritos> call, Response<Favoritos> response) {
                    Log.d("FAVORITOS", "Código HTTP: " + response.code());
                    if (response.isSuccessful()) {
                        esFavorito = true;
                        botonCorazon.setImageResource(R.drawable.corazon);

                        Toast.makeText(requireContext(), "Guardado en favoritos", Toast.LENGTH_SHORT).show();
                    }  else {
                        try {
                            Log.e("FAVORITOS", "Error: " + response.errorBody().string());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        Toast.makeText(requireContext(),
                                "Error al guardar: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }


                @Override
                public void onFailure(Call<Favoritos> call, Throwable throwable) {
                    throwable.printStackTrace();
                    Toast.makeText(requireContext(), "Error al guardar el favorito", Toast.LENGTH_SHORT).show();
                }
            });

        } else {

            // eliminar de favoritos
            Call<Void> llamada = apiService.deleteFavorito(userId, nombreEvento);

            llamada.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {

                    if (response.isSuccessful()) {
                        esFavorito = false;
                        botonCorazon.setImageResource(R.drawable.corazon_vacio);

                        Toast.makeText(requireContext(), "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable throwable) {
                    throwable.printStackTrace();
                    Toast.makeText(requireContext(), "Error al eliminar el favorito", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // consultar si ese evento ya es favorito
    private void consultarFavorito() {
        if (userId == -1) {
            return;
        }

        RetrofitClient retrofitClient = new RetrofitClient();
        ApiService apiService = retrofitClient.getApi();

        Call<List<Favoritos>> llamada = apiService.getFavoritos(userId);

        llamada.enqueue(new Callback<List<Favoritos>>() {
            @Override
            public void onResponse(Call<List<Favoritos>> call, Response<List<Favoritos>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    esFavorito = false;
                    for (Favoritos favorito : response.body()) {
                        if (favorito.getEvento().getNombre().equals(nombreEvento)) {
                            esFavorito = true;
                            break;
                        }
                    }
                     if (esFavorito) { // si es favorito rellena el corazón, si no queda vacío
                        botonCorazon.setImageResource(R.drawable.corazon);
                    } else {
                        botonCorazon.setImageResource(R.drawable.corazon_vacio);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Favoritos>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });

    }

    // ahora para configurar cómo se va a ver el dialog
    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();

        if (dialog != null && dialog.getWindow() != null) { // para que se aprecien las esquinas redondeadas configuradas en el xml
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.92); // para que el dialog sea más ancho
            int alto = (int) (getResources().getDisplayMetrics().heightPixels * 0.70); // y alto

            window.setLayout(ancho, alto);
        }
    }
}