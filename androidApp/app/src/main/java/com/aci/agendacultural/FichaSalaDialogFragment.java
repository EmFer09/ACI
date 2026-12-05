package com.aci.agendacultural;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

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


    private EventosAdapter adapter;
    private ArrayList<Eventos> listaEventos;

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
        int salaId = getArguments().getInt(ARG_SALA_ID);

        nombreSala = vista.findViewById(R.id.nombreSalaFichaEv);
        direccion = vista.findViewById(R.id.direccionEvento);
        web = vista.findViewById(R.id.webSala);

        RecyclerView recyclerView = vista.findViewById(R.id.lista_eventos_salas);
        listaEventos = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EventosAdapter(listaEventos, evento -> { // para que cuando se haga click en un evento de la lista se abra su dialog
            FichaEventoDialogFragment dialogo = FichaEventoDialogFragment.newInstance(evento.getNombre());
            dialogo.show(getParentFragmentManager(), FichaEventoDialogFragment.TAG);
        });
        recyclerView.setAdapter(adapter);

        RetrofitClient retrofitClient = new RetrofitClient();
        ApiService apiService = retrofitClient.getApi();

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
                    listaEventos.clear();

                    Set<String> nombres = new HashSet<>();
                    LocalDate hoy = LocalDate.now();

                    for (Eventos evento : response.body()) {

                        LocalDate inicio = LocalDate.parse(evento.getFechaInicio());
                        boolean esFuturo = false;

                        if ("película".equals(evento.getCategoria())) {
                            esFuturo = !inicio.isBefore(hoy);

                        } else if ("expo".equals(evento.getCategoria())) {
                            LocalDate fin = LocalDate.parse(evento.getFechaFinal());
                            esFuturo = !fin.isBefore(hoy);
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
