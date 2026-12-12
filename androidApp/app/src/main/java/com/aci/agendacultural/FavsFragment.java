package com.aci.agendacultural;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.aci.agendacultural.adapter.EventosAdapter;
import com.aci.agendacultural.adapter.SalasAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;
import com.aci.agendacultural.model.Favoritos;
import com.aci.agendacultural.model.Salas;
import com.aci.agendacultural.model.SalasFavoritas;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.List;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class FavsFragment extends Fragment {

    private RecyclerView lista_favs;
    private MaterialButtonToggleGroup filtroFavs;

    private List<Favoritos> listaFavoritos;
    private List<SalasFavoritas> listaSalasFavoritas;

    private List<Eventos> listaEventos;
    private List<Salas> listaSalas;

    private EventosAdapter eventosAdapter;
    private SalasAdapter salasAdapter;

    private ApiService apiService;
    private int userId;


    public FavsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_favs, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listaFavoritos = new ArrayList<>();
        listaSalasFavoritas = new ArrayList<>();

        listaEventos = new ArrayList<>();
        listaSalas = new ArrayList<>();

        lista_favs = view.findViewById(R.id.lista_favs);
        filtroFavs = view.findViewById(R.id.filtro_botones_pelis_expos);

        lista_favs.setLayoutManager(new LinearLayoutManager(requireContext()));

        // se recupera el usuario que ha iniciado sesión
        SharedPreferences preferencias = requireContext()
                .getSharedPreferences("sesion", Context.MODE_PRIVATE);

        userId = preferencias.getInt("userId", -1);

        RetrofitClient retrofitClient = new RetrofitClient(requireContext());
        apiService = retrofitClient.getApi();

        // inicializo los adaptadores
        eventosAdapter = new EventosAdapter(listaEventos, evento -> {
            FichaEventoDialogFragment dialog = FichaEventoDialogFragment.newInstance(evento.getNombre());

            dialog.show(getParentFragmentManager(), FichaEventoDialogFragment.TAG);
        });

        salasAdapter = new SalasAdapter(listaSalas, sala -> {
            FichaSalaDialogFragment dialog = FichaSalaDialogFragment.newInstance(sala.getSalaId());

            dialog.show(getParentFragmentManager(), FichaSalaDialogFragment.TAG);
        });

        // su muestran los eventos por defecto
        lista_favs.setAdapter(eventosAdapter);

        // listener de los botones
        filtroFavs.addOnButtonCheckedListener((group, checkedId, isChecked) -> {

            if (!isChecked) return;
            if (checkedId == R.id.boton_eventos) {
                lista_favs.setAdapter(eventosAdapter);

            } else if (checkedId == R.id.boton_salas) {
                lista_favs.setAdapter(salasAdapter);
            }
        });

        // cargar los favoritos
        cargarEventosFavoritos();
        cargarSalasFavoritas();
    }

    private void cargarEventosFavoritos() {

        Call<List<Favoritos>> llamada = apiService.getFavoritos(userId);

        llamada.enqueue(new Callback<List<Favoritos>>() {

            @Override
            public void onResponse(Call<List<Favoritos>> call, Response<List<Favoritos>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    listaFavoritos.clear();
                    listaFavoritos.addAll(response.body());

                    listaEventos.clear();

                    for (Favoritos favorito : listaFavoritos) {
                        if (favorito.getEvento() != null) {
                            listaEventos.add(favorito.getEvento());
                        }
                    }
                    eventosAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Favoritos>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }

    private void cargarSalasFavoritas() {

        Call<List<SalasFavoritas>> llamada = apiService.getSalasFavoritas(userId);

        llamada.enqueue(new Callback<List<SalasFavoritas>>() {

            @Override
            public void onResponse(Call<List<SalasFavoritas>> call, Response<List<SalasFavoritas>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    listaSalasFavoritas.clear();
                    listaSalasFavoritas.addAll(response.body());

                    listaSalas.clear();

                    for (SalasFavoritas favorito : listaSalasFavoritas) {
                        if (favorito.getSala() != null) {
                            listaSalas.add(favorito.getSala());
                        }
                    }
                    salasAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<SalasFavoritas>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }

}