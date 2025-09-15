package com.example.organizadortareas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizadortareas.R;
import com.example.organizadortareas.model.Tarea;

import java.util.List;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.TareaViewHolder> {
    private List<Tarea> tareas;
    private OnTareaClickListener listener;

    public interface OnTareaClickListener {
        void onTareaClick(int position);
        void onTareaCompletada(int position, boolean completada);
        void onTareaEliminada(int position);
    }

    public TareaAdapter(List<Tarea> tareas, OnTareaClickListener listener) {
        this.tareas = tareas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tarea tarea = tareas.get(position);
        holder.bind(tarea, position);
    }

    @Override
    public int getItemCount() {
        return tareas.size();
    }

    public void actualizarTareas(List<Tarea> nuevasTareas) {
        this.tareas = nuevasTareas;
        notifyDataSetChanged();
    }

    public Tarea getTareaAt(int position) {
        return tareas.get(position);
    }

    public void actualizarTarea(int position, Tarea tarea) {
        if (position >= 0 && position < tareas.size()) {
            tareas.set(position, tarea);
            notifyItemChanged(position);
        }
    }

    class TareaViewHolder extends RecyclerView.ViewHolder {
        private TextView textTitulo;
        private TextView textDescripcion;
        private CheckBox checkboxCompletada;
        private ImageButton btnEliminar;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitulo = itemView.findViewById(R.id.text_titulo);
            textDescripcion = itemView.findViewById(R.id.text_descripcion);
            checkboxCompletada = itemView.findViewById(R.id.checkbox_completada);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar);
        }

        public void bind(Tarea tarea, int position) {
            textTitulo.setText(tarea.getTitulo());
            textDescripcion.setText(tarea.getDescripcion());
            
            // Configurar el estilo visual según el estado
            actualizarEstadoVisual(tarea.isEstado());

            // Configurar el checkbox con manejo seguro
            checkboxCompletada.setOnCheckedChangeListener(null);
            checkboxCompletada.setChecked(tarea.isEstado());
            
            checkboxCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null && isChecked != tarea.isEstado()) {
                    listener.onTareaCompletada(position, isChecked);
                }
            });

            // Click en el área de información para editar
            View layoutInfo = itemView.findViewById(R.id.layout_tarea_info);
            layoutInfo.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTareaClick(position);
                }
            });

            btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTareaEliminada(position);
                }
            });
        }
        
        private void actualizarEstadoVisual(boolean completada) {
            if (completada) {
                textTitulo.setAlpha(0.6f);
                textDescripcion.setAlpha(0.6f);
                textTitulo.setPaintFlags(textTitulo.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                textTitulo.setAlpha(1.0f);
                textDescripcion.setAlpha(1.0f);
                textTitulo.setPaintFlags(textTitulo.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            }
        }
    }
}
