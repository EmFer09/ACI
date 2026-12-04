package com.aci.agendacultural.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aci.agendacultural.R;
import com.aci.agendacultural.model.Eventos;

import java.util.List;


public class EventosAdapter extends RecyclerView.Adapter<EventosAdapter.EventosViewHolder> {
    private List<Eventos> listaEventos;
    private OnEventoClickListener listener;

    // constructor
    public EventosAdapter(List<Eventos> listaEventos, OnEventoClickListener listener) {
        this.listaEventos = listaEventos;
        this.listener = listener;
    }

    // ViewHolder para que se cargue el item_eventos y cada elemento se rellene con info de la api
    public static class EventosViewHolder extends RecyclerView.ViewHolder {

        TextView titulo, sala, fechaInicio, fechaFinal, separador;
        LinearLayout horasContainer;

        public EventosViewHolder(@NonNull View itemView) {
            super(itemView);

            titulo = itemView.findViewById(R.id.tituloEventoLista);
            sala = itemView.findViewById(R.id.nombreSalaFichaEv);
            fechaInicio = itemView.findViewById(R.id.diaEvento);
            fechaFinal = itemView.findViewById(R.id.fechaFinalEv);
            separador = itemView.findViewById(R.id.separadorFechas);
            horasContainer = itemView.findViewById(R.id.horasContainer);
        }
    }

    @NonNull
    @Override
    public EventosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_eventos, parent, false);

        return new EventosViewHolder(vista);
    }

    // rellena cada elemento con los datos del evento correspondiente
    @Override
    public void onBindViewHolder(@NonNull EventosViewHolder holder, int position) {

        Eventos eventos = listaEventos.get(position);

        holder.titulo.setText(eventos.getNombre());
        holder.sala.setText(eventos.getSala().getNombre());
        holder.fechaInicio.setText(eventos.getFechaInicio());

        if (eventos.getFechaFinal() != null) {
            holder.fechaFinal.setText(eventos.getFechaFinal());
            holder.fechaFinal.setVisibility(View.VISIBLE);
            holder.separador.setVisibility(View.VISIBLE);
        } else {
            holder.fechaFinal.setVisibility(View.GONE);
            holder.separador.setVisibility(View.GONE);
        }

        holder.horasContainer.removeAllViews();

        if (eventos.getHora() != null) { // creo el textview de las horas desde aquí para que salgan en una lista horizontal

            TextView tvHora = new TextView(holder.itemView.getContext());

            tvHora.setText(eventos.getHora());
            tvHora.setTextSize(12);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(12, 0, 0, 0);

            tvHora.setLayoutParams(params);

            holder.horasContainer.addView(tvHora);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventoClick(eventos);
            }
        });
    }

    // Devuelve el número de eventos de la lista porque el RecyclerView necesita saber cuántos habrá para representarlos
    @Override
    public int getItemCount() {
        return listaEventos.size();
    }

    // ahora para que cada vez que se pulse un evento de la lista se abra el fragment
    public interface OnEventoClickListener {
        void onEventoClick(Eventos evento);
    }
}