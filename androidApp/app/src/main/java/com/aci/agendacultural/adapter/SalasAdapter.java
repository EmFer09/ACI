package com.aci.agendacultural.adapter;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aci.agendacultural.R;
import com.aci.agendacultural.model.Salas;

import java.util.List;

public class SalasAdapter extends RecyclerView.Adapter<SalasAdapter.SalasViewHolder> {

    private List<Salas> listaSalas;

    private OnSalaClickListener listener;

    public interface OnSalaClickListener {
        void onSalaClick(Salas sala);
    }

    public SalasAdapter(List<Salas> listaSalas, OnSalaClickListener listener) {
        this.listaSalas = listaSalas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SalasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_salas, parent, false);

        return new SalasViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalasViewHolder holder, int position) {
        Salas sala = listaSalas.get(position);

        holder.nombre.setText(sala.getNombre());
        holder.direccion.setText(sala.getDireccion());
        holder.web.setText(sala.getWeb());
        holder.itemView.setOnClickListener(v -> {
            listener.onSalaClick(sala);
        });
    }

    @Override
    public int getItemCount() {
        return listaSalas.size();
    }

    public static class SalasViewHolder extends RecyclerView.ViewHolder {

        TextView nombre, direccion, web;

        public SalasViewHolder(@NonNull View itemView) {
            super(itemView);

            nombre = itemView.findViewById(R.id.nombreSalaFichaEv);
            direccion = itemView.findViewById(R.id.direccionEvento);
            web = itemView.findViewById(R.id.webSala);
        }
    }

}
