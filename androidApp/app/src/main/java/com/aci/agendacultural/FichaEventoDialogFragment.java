package com.aci.agendacultural;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aci.agendacultural.adapter.HorariosAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;

import java.util.ArrayList;
import java.util.List;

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

    private Button botonCorazon;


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
        String nombreEvento = getArguments().getString(ARG_EVENTO_NOMBRE); // se recupera el nombre


        // ahora poblamos la ficha con los datos del evento
        tituloEvento = vista.findViewById(R.id.tituloEventoFicha);
        nombreSala = vista.findViewById(R.id.nombreSalaFichaEv);
        descripcionEvento = vista.findViewById(R.id.descripcionEvento);
        fechaFinal = vista.findViewById(R.id.fechaFinalEv);
        fechaInicio = vista.findViewById(R.id.diaEvento);
        botonCorazon = vista.findViewById(R.id.boton_corazon);

        botonCorazon.setOnClickListener(v -> guardarFavorito()); // preparo el botón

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

        // cuando se guarde: Toast.makeText(requireContext(), "Guardado con éxito", Toast.LENGTH_SHORT).show();
        // y si ya está guardado: Toast.makeText(requireContext(), "Este evento ya está en favoritos", Toast.LENGTH_SHORT).show();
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