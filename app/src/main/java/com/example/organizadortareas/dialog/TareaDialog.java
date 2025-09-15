package com.example.organizadortareas.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.organizadortareas.R;
import com.example.organizadortareas.model.Tarea;

public class TareaDialog extends DialogFragment {
    public interface OnTareaGuardadaListener {
        void onTareaGuardada(Tarea tarea);
    }

    private OnTareaGuardadaListener listener;
    private Tarea tareaEditar;
    private EditText editTitulo;
    private EditText editDescripcion;

    public static TareaDialog newInstance() {
        return new TareaDialog();
    }

    public static TareaDialog newInstance(Tarea tarea) {
        TareaDialog dialog = new TareaDialog();
        dialog.tareaEditar = tarea;
        return dialog;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnTareaGuardadaListener) {
            listener = (OnTareaGuardadaListener) context;
        } else {
            throw new RuntimeException(context.toString() + " debe implementar OnTareaGuardadaListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_tarea, null);

        editTitulo = view.findViewById(R.id.edit_titulo);
        editDescripcion = view.findViewById(R.id.edit_descripcion);

        // Si estamos editando una tarea, cargar los datos
        if (tareaEditar != null) {
            editTitulo.setText(tareaEditar.getTitulo());
            editDescripcion.setText(tareaEditar.getDescripcion());
        }

        builder.setView(view)
                .setTitle(tareaEditar != null ? "Editar Tarea" : "Nueva Tarea")
                .setPositiveButton("Guardar", (dialog, id) -> {
                    String titulo = editTitulo.getText().toString().trim();
                    String descripcion = editDescripcion.getText().toString().trim();

                    if (!titulo.isEmpty() && !descripcion.isEmpty()) {
                        Tarea tarea = tareaEditar != null ? tareaEditar : new Tarea();
                        tarea.setTitulo(titulo);
                        tarea.setDescripcion(descripcion);
                        
                        if (listener != null) {
                            listener.onTareaGuardada(tarea);
                        }
                    }
                })
                .setNegativeButton("Cancelar", (dialog, id) -> {
                    // Cancelar
                });

        return builder.create();
    }
}
