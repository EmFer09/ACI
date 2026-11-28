package com.aci.agendacultural;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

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
        return dialog;
    }
}