package com.aci.agendacultural;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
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

import com.aci.agendacultural.adapter.EventosAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;
import com.aci.agendacultural.model.Salas;
import com.aci.agendacultural.model.SalasFavoritas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FichaSalaDialogFragment extends DialogFragment {

    public static final String TAG ="FichaSalaDialog";

    private TextView nombreSala;
    private TextView direccion;
    private TextView web;
    private static final String ARG_SALA_ID = "salaId";

    private ImageButton botonCorazon;
    private int usuarioId;
    private int salaId;
    private boolean esSalaFavorita = false;


    private EventosAdapter adapter;
    private ArrayList<Eventos> listaEventos;

    private ApiService apiService;

    public static FichaSalaDialogFragment newInstance(int salaId) {
        FichaSalaDialogFragment dialog = new FichaSalaDialogFragment();

        Bundle args = new Bundle();
        args.putInt(ARG_SALA_ID, salaId);

        dialog.setArguments(args);

        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View vista = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_dialog_salas, null);

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(vista);

        salaId = requireArguments().getInt(ARG_SALA_ID);

        SharedPreferences preferencias = requireContext()
                .getSharedPreferences("sesion", Context.MODE_PRIVATE);

        usuarioId = preferencias.getInt("userId", -1);

        // inicializo retrofit antes de nada
        RetrofitClient retrofitClient = new RetrofitClient(requireContext());
        apiService = retrofitClient.getApi();

        nombreSala = vista.findViewById(R.id.nombreSalaFichaEv);
        direccion = vista.findViewById(R.id.direccionEvento);
        web = vista.findViewById(R.id.webSala);
        botonCorazon = vista.findViewById(R.id.boton_corazon);

        consultarFavorito(); // consulta si ya está en fav o no

        botonCorazon.setOnClickListener(v -> guardarSalaFav()); // preparo el botón


        RecyclerView recyclerView = vista.findViewById(R.id.lista_eventos_salas);
        listaEventos = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EventosAdapter(listaEventos, evento -> { // para que cuando se haga click en un evento de la lista se abra su dialog
            FichaEventoDialogFragment dialogo = FichaEventoDialogFragment.newInstance(evento.getNombre());
            dialogo.show(getParentFragmentManager(), FichaEventoDialogFragment.TAG);
        });

        recyclerView.setAdapter(adapter);

        // primero se recuperan los datos de esa sala
        Call<Salas> llamadaSala = apiService.findSalaById(salaId);
        llamadaSala.enqueue(new Callback<Salas>() {
            @Override
            public void onResponse(Call<Salas> call, Response<Salas> response) {
                if (response.isSuccessful() && response.body() != null ) {
                    Salas sala = response.body();
                    nombreSala.setText(sala.getNombre());
                    web.setText(sala.getWeb());
                    direccion.setText((sala.getDireccion()));
                }
            }

            @Override
            public void onFailure(Call<Salas> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });

        // y luego los eventos para la lista de eventos en esa sala
        Call<List<Eventos>> llamadaEventos = apiService.findBySala(salaId); // se filtran los eventos por id de sala

        llamadaEventos.enqueue(new Callback<List<Eventos>>() {
            @Override
            public void onResponse(Call<List<Eventos>> call, Response<List<Eventos>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaEventos.clear();

                    Set<String> nombres = new HashSet<>();
                    LocalDate hoy = LocalDate.now();

                    for (Eventos evento : response.body()) {

                        LocalDate inicio = LocalDate.parse(evento.getFechaInicio());
                        boolean esFuturo = false;

                        if ("película".equals(evento.getCategoria())) {
                            esFuturo = !inicio.isBefore(hoy);

                        } else if ("expo".equals(evento.getCategoria())) {

                            // lo mismo del nullpointer exception que cierra la app porque hay una expo que no tiene fecha final
                            if (evento.getFechaFinal() != null) {
                                LocalDate fin = LocalDate.parse(evento.getFechaFinal());
                                esFuturo = !fin.isBefore(hoy);
                            } else {
                                esFuturo = true;
                            }
                        }

                        if (esFuturo && nombres.add(evento.getNombre())) {
                            listaEventos.add(evento);
                        }
                    }
                    adapter.notifyDataSetChanged();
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
    private void guardarSalaFav() {

        RetrofitClient retrofitClient = new RetrofitClient(requireContext());
        apiService = retrofitClient.getApi();

        if (!esSalaFavorita) {

            // añadir a favoritos
            Call<SalasFavoritas> llamada = apiService.addSalaFavorita(usuarioId, salaId);

            llamada.enqueue(new Callback<SalasFavoritas>() {
                @Override
                public void onResponse(Call<SalasFavoritas> call, Response<SalasFavoritas> response) {

                    if (response.isSuccessful()) {
                        esSalaFavorita = true;
                        botonCorazon.setImageResource(R.drawable.corazon);

                        Toast.makeText(requireContext(), "Guardada en favoritos", Toast.LENGTH_SHORT).show();
                    }  else {
                        Toast.makeText(requireContext(),
                                "Error al guardar: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<SalasFavoritas> call, Throwable throwable) {
                    throwable.printStackTrace();
                    Toast.makeText(requireContext(), "Error al guardar la sala en favoritos", Toast.LENGTH_SHORT).show();
                }
            });

        } else {

            // eliminar de favoritos
            Call<Void> llamada = apiService.deleteSalaFavorita(usuarioId, salaId);

            llamada.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {

                    if (response.isSuccessful()) {
                        esSalaFavorita = false;
                        botonCorazon.setImageResource(R.drawable.corazon_vacio);

                        Toast.makeText(requireContext(), "Eliminada de favoritos", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(),
                                "Error al eliminar: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable throwable) {
                    throwable.printStackTrace();
                    Toast.makeText(requireContext(), "Error al eliminar la sala favorita", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // consultar si ese evento ya es favorito
    private void consultarFavorito() {
        if (usuarioId == -1) {
            return;
        }

        Call<List<SalasFavoritas>> llamada = apiService.getSalasFavoritas(usuarioId);

        llamada.enqueue(new Callback<List<SalasFavoritas>>() {
            @Override
            public void onResponse(Call<List<SalasFavoritas>> call, Response<List<SalasFavoritas>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    esSalaFavorita = false;
                    for (SalasFavoritas salaFav : response.body()) {
                        if (salaFav.getSalaId() != null && salaFav.getSalaId() == salaId) {
                            esSalaFavorita = true;
                            break;
                        }
                    }
                    if (esSalaFavorita) { // si es favorito rellena el corazón, si no queda vacío
                        botonCorazon.setImageResource(R.drawable.corazon);
                    } else {
                        botonCorazon.setImageResource(R.drawable.corazon_vacio);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<SalasFavoritas>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });

    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();

        if (dialog != null && dialog.getWindow() != null) { // para que se aprecien las esquinas redondeadas configuradas en el xml
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.92); // para que el dialog sea más ancho
            int alto = (int) (getResources().getDisplayMetrics().heightPixels * 0.80); // y alto

            window.setLayout(ancho, alto);
        }
    }
}
