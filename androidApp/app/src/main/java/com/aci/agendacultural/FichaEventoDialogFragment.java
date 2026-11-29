package com.aci.agendacultural;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FichaEventoDialogFragment extends DialogFragment {
    public static final String TAG = "FichaEventoDialog";
    private static final String ARG_EVENTO_ID = "eventoId";

    public static FichaEventoDialogFragment newInstance(int eventoId) {

        FichaEventoDialogFragment dialog = new FichaEventoDialogFragment();

        Bundle args = new Bundle();
        args.putInt(ARG_EVENTO_ID, eventoId);

        dialog.setArguments(args);

        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        View vista = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_dialog_eventos, null);

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(vista);

        // ahora poblamos la ficha con los datos del evento
        tituloEvento = vista.findViewById(R.id.tituloEventoFicha);
        nombreSala = vista.findViewById(R.id.nombreSalaFichaEv);
        descripcionEvento = vista.findViewById(R.id.descripcionEvento);

        // como los horarios van dentro de un recyclerview hay que buscarlo por esa categoría y rellenarlo como cuando la lista de eventos en EventosFragment
        RecyclerView recyclerView = vista.findViewById(R.id.tablaHorariosDialogEv);
        recyclerHoras = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));



        return dialog;

    // ahora para configurar cómo se va a ver el dialog
    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();

        if(dialog != null && dialog.getWindow() != null) { // para que se aprecien las esquinas redondeadas configuradas en el xml
            Window window = dialog.getWindow();
            window.setBackgroundDrawable( new ColorDrawable(Color.TRANSPARENT));

            DisplayMetrics metrics = getResources().getDisplayMetrics();
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.92); // para que el dialog sea más ancho
            int alto = (int) (getResources().getDisplayMetrics().heightPixels * 0.70); // y alto

            window.setLayout(ancho, alto);
        }
    }
}