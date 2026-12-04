package com.tecnm.fixitq.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tecnm.fixitq.databinding.ItemIncidenciaBinding;
import com.tecnm.fixitq.model.Incidencia;
import java.util.ArrayList;
import java.util.List;

public class IncidenciaAdapter extends RecyclerView.Adapter<IncidenciaAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Incidencia incidencia);
    }

    private final List<Incidencia> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public IncidenciaAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Incidencia> nuevaLista) {
        items.clear();
        if (nuevaLista != null) {
            items.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemIncidenciaBinding binding = ItemIncidenciaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Incidencia item = items.get(position);
        holder.binding.tvTitulo.setText(item.getTitulo() != null ? item.getTitulo() : "Sin título");
        holder.binding.tvEdificio.setText("Edificio: " + (item.getEdificio() != null ? item.getEdificio() : "No especificado"));
        holder.binding.tvEstatus.setText(item.getEstatus() != null ? item.getEstatus() : Incidencia.ESTATUS_PENDIENTE);
        holder.binding.tvPrioridad.setText("Prioridad: " + (item.getPrioridad() != null ? item.getPrioridad() : Incidencia.PRIORIDAD_MEDIA));

        int totalFotos = item.getFotos() != null ? item.getFotos().size() : 0;
        int totalComentarios = item.getComentarios() != null ? item.getComentarios().size() : 0;
        holder.binding.tvMeta.setText("Fotos: " + totalFotos + " • Comentarios: " + totalComentarios);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemIncidenciaBinding binding;

        ViewHolder(ItemIncidenciaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}