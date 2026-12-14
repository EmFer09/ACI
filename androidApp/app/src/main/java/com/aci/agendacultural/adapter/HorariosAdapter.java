package com.aci.agendacultural.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aci.agendacultural.R;
import com.aci.agendacultural.model.Eventos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HorariosAdapter extends RecyclerView.Adapter<HorariosAdapter.HorariosViewHolder> {

    // private List<Eventos> listaHorarios;
    private List<String> fechas;
    private Map<String, List<String>> horasPorFecha;

    public HorariosAdapter(List<Eventos> listaHorarios) {

        // this.listaHorarios = listaHorarios;
        horasPorFecha = new LinkedHashMap<>();

        // para agrupar las sesiones por fecha y que no se repitan las fechas
        for (Eventos evento : listaHorarios) {
            String fecha = evento.getFechaInicio();
            if (fecha != null) {
                horasPorFecha
                        .computeIfAbsent(fecha, k -> new ArrayList<>())
                        .add(evento.getHora());
            }
        }
        // guardamos solo una fecha con todas sus sesiones
        fechas = new ArrayList<>(horasPorFecha.keySet());
    }

    // ViewHolder para que se cargue el item_eventos y cada elemento se rellene con info de la api
    public static class HorariosViewHolder extends RecyclerView.ViewHolder {

        TextView fecha;
        LinearLayout horas;

        public HorariosViewHolder(@NonNull View itemView) {
            super(itemView);

            fecha = itemView.findViewById(R.id.fechaInicioRecycler);
            horas = itemView.findViewById(R.id.horasRecycler);
        }
    }

    // se indica la vista que se va a usar
    @NonNull
    @Override
    public HorariosViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fechas_ev_dialog, parent, false);

        return new HorariosViewHolder(vista);
    }

    // metodo que asocia los datos con la posición concreta de la vista
    @Override
    public void onBindViewHolder(@NonNull HorariosViewHolder holder, int position) {

        // Eventos eventos = listaHorarios.get(position);
        String fecha = fechas.get(position);

        holder.fecha.setText(fecha);

        // limpio las horas anteriores
        holder.horas.removeAllViews();

        // recupero las horas de esa fecha
        List<String> horas = horasPorFecha.get(fecha);

        // String fechaI = eventos.getFechaInicio(); // guardo la fecha en una variable y se almacena en el id de su textview
        // holder.fecha.setText(fechaI);

        /* ArrayList<String> horas = new ArrayList<>(); // uso un Array para guardar todas las horas de una misma fecha

        for (Eventos fechaEvento : listaHorarios) { // uso un bucle for each para recorrer los objs Eventos y los horarios y busacr las horas que pertenezcan a la misma fecha
            if (fechaI.equals(fechaEvento.getFechaInicio())) {
                horas.add(fechaEvento.getHora());
            }
        }

        /
        holder.horas.removeAllViews(); */

        // creo los textviews que mostrarán las horas desde aquí para que dependan exactamente de las sesiones que existan
        for (String hora : horas) {

            TextView textoHora = new TextView(holder.itemView.getContext());

            textoHora.setText(hora);
            textoHora.setTextSize(18);

            holder.horas.addView(textoHora);
        }


    }

    @Override
    public int getItemCount() {
        return fechas.size();
    }


}
