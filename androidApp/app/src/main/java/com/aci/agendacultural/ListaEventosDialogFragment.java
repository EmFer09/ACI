package com.aci.agendacultural;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;

import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import com.aci.agendacultural.adapter.EventosAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ListaEventosDialogFragment extends DialogFragment {

    private static final String ARG_FECHA = "fecha";
    public static final String TAG = "ListaEventosDialog";
    private LocalDate fechaSeleccionada;
    private RecyclerView lista_eventos;
    private List<Eventos> listaEventos;
    private EventosAdapter adapter;
    private ApiService apiService;
    private MaterialButtonToggleGroup filtroCategorias;
    private Map<String, List<String>> horariosPorEvento;


    public ListaEventosDialogFragment() {
        // Required empty public constructor
    }

    public static ListaEventosDialogFragment newInstance(LocalDate fechaSeleccionada) {
        ListaEventosDialogFragment fragment = new ListaEventosDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_FECHA, fechaSeleccionada.toString()); // guarda la fecha en String, ya que Bundle no admite ese tipo de dato

        fragment.setArguments(args);
        return fragment;
    }

    private void cargarEventos(String categoria) {
        // se pide a la API los eventos filtrados por categoría primero creando un objeto llamado filtro que representa la petición HTTP
        Call<List<Eventos>> filtro = apiService.findByCategoria(categoria);

        filtro.enqueue(new Callback<List<Eventos>>() {
            @Override //si va bien
            public void onResponse(Call<List<Eventos>> call, Response<List<Eventos>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    listaEventos.clear();


                    // como en eventos guardo nombre en un hash para que no salgan todos los registros de una misma película
                    Set<String> nombres = new HashSet<>();

                    for (Eventos evento : response.body()) {

                        LocalDate inicio = LocalDate.parse(evento.getFechaInicio());
                        boolean aplicaFecha = false;

                        if ("película".equals(evento.getCategoria())) {
                            aplicaFecha = fechaSeleccionada.isEqual(inicio);

                        } else if ("expo".equals(evento.getCategoria())) {
                            // ahora se calcula si hay alguna exposición en la fechaSeleccionada (metodo parecido al que hice ne CalendarFragment) teniendo en cuenta que la fecha final puede ser null
                            if (evento.getFechaFinal() != null) {
                                LocalDate fin = LocalDate.parse(evento.getFechaFinal());
                                aplicaFecha = !fechaSeleccionada.isBefore(inicio) && !fechaSeleccionada.isAfter(fin);
                            } else {
                                aplicaFecha = !fechaSeleccionada.isBefore(inicio);
                            }
                        }

                        if (aplicaFecha && nombres.add(evento.getNombre())) {
                            listaEventos.add(evento);
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            }
            @Override // si la petición falla
            public void onFailure(Call<List<Eventos>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            // le paso la fecha seleccionada para luego filtrar por fecha, para eso hay que pasar el String a LocalDate para luego poder comparar la fecha y poder filtrar por ella
            String fecha = getArguments().getString(ARG_FECHA);
            fechaSeleccionada = LocalDate.parse(fecha);

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_dialog_lista_eventos, container, false);
        lista_eventos = vista.findViewById(R.id.lista_eventos_calendario);
        filtroCategorias = vista.findViewById(R.id.filtro_botones_pelis_expos);

        listaEventos = new ArrayList<>();
        horariosPorEvento = new HashMap<>();

        lista_eventos.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        adapter = new EventosAdapter(listaEventos, evento -> { // se llama al adapter creado en EventosAdapter

            FichaEventoDialogFragment dialog = FichaEventoDialogFragment.newInstance(evento.getNombre()); // para mostrar el dialog
            dialog.show(getParentFragmentManager(), FichaEventoDialogFragment.TAG);
        });
        lista_eventos.setAdapter(adapter); // asocio el adapter al View

        // ahora se carga retrofit
        RetrofitClient retrofitClient = new RetrofitClient(requireContext());
        apiService = retrofitClient.getApi();

        cargarEventos("expo"); // para que by default se carguen las exposiciones y luego al pulsar el botón cambie la lista:
        filtroCategorias.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.boton_expos) {
                    cargarEventos("expo");
                } else if (checkedId == R.id.boton_pelis) {
                    cargarEventos("película");
                }
            }
        });

        return vista;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();

        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.92);
            int alto = (int) (getResources().getDisplayMetrics().heightPixels * 0.70);

            window.setLayout(ancho, alto);
        }
    }
}