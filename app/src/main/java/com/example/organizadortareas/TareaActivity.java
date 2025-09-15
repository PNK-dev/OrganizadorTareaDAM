package com.example.organizadortareas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.organizadortareas.dao.TareaDao;
import com.example.organizadortareas.model.Tarea;

public class TareaActivity extends AppCompatActivity {
    
    private EditText editTitulo;
    private EditText editDescripcion;
    private CheckBox checkboxCompletada;
    private Button btnGuardar;
    private Button btnEliminar;
    private TextView textFechaCreacion;
    
    private TareaDao tareaDao;
    private Tarea tarea;
    private boolean esEdicion = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarea);
        
        inicializarComponentes();
        configurarToolbar();
        inicializarDAO();
        cargarDatos();
        configurarEventos();
    }
    
    private void inicializarComponentes() {
        editTitulo = findViewById(R.id.edit_titulo);
        editDescripcion = findViewById(R.id.edit_descripcion);
        checkboxCompletada = findViewById(R.id.checkbox_completada);
        btnGuardar = findViewById(R.id.btn_guardar);
        btnEliminar = findViewById(R.id.btn_eliminar);
        textFechaCreacion = findViewById(R.id.text_fecha_creacion);
    }
    
    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detalle de Tarea");
        }
    }
    
    private void inicializarDAO() {
        tareaDao = new TareaDao(this);
    }
    
    private void cargarDatos() {
        Intent intent = getIntent();
        if (intent.hasExtra("tarea_id")) {
            int tareaId = intent.getIntExtra("tarea_id", -1);
            if (tareaId > 0) {
                tarea = tareaDao.buscarTareaPorID(tareaId);
                if (tarea != null) {
                    esEdicion = true;
                    mostrarDatosTarea();
                } else {
                    Toast.makeText(this, "Tarea no encontrada", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        }
    }
    
    private void mostrarDatosTarea() {
        if (tarea != null) {
            editTitulo.setText(tarea.getTitulo());
            editDescripcion.setText(tarea.getDescripcion());
            checkboxCompletada.setChecked(tarea.isEstado());
            
            // Mostrar información adicional si es necesario
            textFechaCreacion.setText("ID: " + tarea.get_id());
        }
    }
    
    private void configurarEventos() {
        btnGuardar.setOnClickListener(v -> guardarTarea());
        btnEliminar.setOnClickListener(v -> eliminarTarea());
        
        // Manejo seguro del checkbox
        checkboxCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Solo actualizar visualmente, no guardar automáticamente
            actualizarEstadoVisual(isChecked);
        });
    }
    
    private void actualizarEstadoVisual(boolean completada) {
        if (tarea != null) {
            tarea.setEstado(completada);
            // Actualizar la apariencia visual
            if (completada) {
                editTitulo.setAlpha(0.6f);
                editDescripcion.setAlpha(0.6f);
            } else {
                editTitulo.setAlpha(1.0f);
                editDescripcion.setAlpha(1.0f);
            }
        }
    }
    
    private void guardarTarea() {
        String titulo = editTitulo.getText().toString().trim();
        String descripcion = editDescripcion.getText().toString().trim();
        
        if (titulo.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            if (esEdicion && tarea != null) {
                // Actualizar tarea existente
                tarea.setTitulo(titulo);
                tarea.setDescripcion(descripcion);
                tarea.setEstado(checkboxCompletada.isChecked());
                
                long resultado = tareaDao.modificarTarea(tarea);
                if (resultado > 0) {
                    Toast.makeText(this, "Tarea actualizada exitosamente", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Error al actualizar la tarea", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Crear nueva tarea
                Tarea nuevaTarea = new Tarea();
                nuevaTarea.setTitulo(titulo);
                nuevaTarea.setDescripcion(descripcion);
                nuevaTarea.setEstado(checkboxCompletada.isChecked());
                
                long resultado = tareaDao.modificarTarea(nuevaTarea);
                if (resultado > 0) {
                    Toast.makeText(this, "Tarea creada exitosamente", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Error al crear la tarea", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void eliminarTarea() {
        if (esEdicion && tarea != null) {
            try {
                boolean resultado = tareaDao.eliminarTarea(tarea.get_id());
                if (resultado) {
                    Toast.makeText(this, "Tarea eliminada exitosamente", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Error al eliminar la tarea", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tareaDao != null) {
            tareaDao.cerrarDB();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
