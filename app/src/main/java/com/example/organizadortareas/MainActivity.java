package com.example.organizadortareas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizadortareas.adapter.TareaAdapter;
import com.example.organizadortareas.dao.TareaDao;
import com.example.organizadortareas.dialog.TareaDialog;
import com.example.organizadortareas.model.Tarea;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements 
        TareaDialog.OnTareaGuardadaListener,
        TareaAdapter.OnTareaClickListener {

    // Componentes de UI
    private RecyclerView recyclerTareas;
    private FloatingActionButton fabAgregar;
    private TextView textSinTareas;
    private TareaAdapter adapter;

    // DAO para acceso a datos
    private TareaDao tareaDao;

    // Datos
    private List<Tarea> listaTareas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inicializarComponentes();
        configurarToolbar();
        configurarRecyclerView();
        configurarFAB();
        inicializarDAO();
        cargarTareas();
    }

    private void inicializarComponentes() {
        recyclerTareas = findViewById(R.id.recycler_tareas);
        fabAgregar = findViewById(R.id.fab_agregar);
        textSinTareas = findViewById(R.id.text_sin_tareas);
        listaTareas = new ArrayList<>();
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Organizador de Tareas");
        }
    }

    private void configurarRecyclerView() {
        adapter = new TareaAdapter(listaTareas, this);
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        recyclerTareas.setAdapter(adapter);
    }

    private void configurarFAB() {
        fabAgregar.setOnClickListener(v -> mostrarDialogoAgregarTarea());
    }

    private void inicializarDAO() {
        tareaDao = new TareaDao(this);
    }

    private void cargarTareas() {
        listaTareas.clear();
        listaTareas.addAll(tareaDao.listarTareas());
        adapter.actualizarTareas(listaTareas);
        actualizarVistaSinTareas();
    }

    private void actualizarVistaSinTareas() {
        if (listaTareas.isEmpty()) {
            textSinTareas.setVisibility(View.VISIBLE);
            recyclerTareas.setVisibility(View.GONE);
        } else {
            textSinTareas.setVisibility(View.GONE);
            recyclerTareas.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarDialogoAgregarTarea() {
        TareaDialog dialog = TareaDialog.newInstance();
        dialog.show(getSupportFragmentManager(), "TareaDialog");
    }

    // Implementación de TareaDialog.OnTareaGuardadaListener
    @Override
    public void onTareaGuardada(Tarea tarea) {
        if (tarea.get_id() == null) {
            // Nueva tarea
            long resultado = tareaDao.modificarTarea(tarea);
            if (resultado > 0) {
                Toast.makeText(this, "Tarea agregada exitosamente", Toast.LENGTH_SHORT).show();
                cargarTareas();
            } else {
                Toast.makeText(this, "Error al agregar la tarea", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Editar tarea existente
            long resultado = tareaDao.modificarTarea(tarea);
            if (resultado > 0) {
                Toast.makeText(this, "Tarea actualizada exitosamente", Toast.LENGTH_SHORT).show();
                cargarTareas();
            } else {
                Toast.makeText(this, "Error al actualizar la tarea", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Implementación de TareaAdapter.OnTareaClickListener
    @Override
    public void onTareaClick(int position) {
        try {
            if (position >= 0 && position < listaTareas.size()) {
                Tarea tarea = listaTareas.get(position);
                Intent intent = new Intent(this, TareaActivity.class);
                intent.putExtra("tarea_id", tarea.get_id());
                startActivityForResult(intent, 1);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir la tarea: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTareaCompletada(int position, boolean completada) {
        try {
            if (position >= 0 && position < listaTareas.size()) {
                Tarea tarea = listaTareas.get(position);
                // Crear una copia de la tarea para evitar problemas de referencia
                Tarea tareaActualizada = new Tarea(tarea.get_id(), tarea.getTitulo(), tarea.getDescripcion(), completada);
                
                long resultado = tareaDao.modificarTarea(tareaActualizada);
                if (resultado > 0) {
                    // Actualizar la lista local
                    tarea.setEstado(completada);
                    String mensaje = completada ? "Tarea completada" : "Tarea marcada como pendiente";
                    Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                    adapter.actualizarTarea(position, tarea);
                } else {
                    Toast.makeText(this, "Error al actualizar el estado", Toast.LENGTH_SHORT).show();
                    // Revertir el cambio en la UI
                    adapter.actualizarTarea(position, tarea);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            // Recargar la lista completa para evitar inconsistencias
            cargarTareas();
        }
    }

    @Override
    public void onTareaEliminada(int position) {
        try {
            if (position >= 0 && position < listaTareas.size()) {
                Tarea tarea = listaTareas.get(position);
                boolean resultado = tareaDao.eliminarTarea(tarea.get_id());
                
                if (resultado) {
                    Toast.makeText(this, "Tarea eliminada exitosamente", Toast.LENGTH_SHORT).show();
                    listaTareas.remove(position);
                    adapter.notifyItemRemoved(position);
                    actualizarVistaSinTareas();
                } else {
                    Toast.makeText(this, "Error al eliminar la tarea", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            cargarTareas();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Recargar la lista cuando se regrese de editar una tarea
            cargarTareas();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerrar conexión a la base de datos
        if (tareaDao != null) {
            tareaDao.cerrarDB();
        }
    }
}