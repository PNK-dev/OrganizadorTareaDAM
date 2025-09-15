package com.example.organizadortareas.dao;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.organizadortareas.config.DBHelper;
import com.example.organizadortareas.model.Tarea;

import java.util.ArrayList;
import java.util.List;

public class TareaDao {
    private DBHelper helper;
    private SQLiteDatabase database;

    public TareaDao(Context context) {
        helper = new DBHelper(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null) {
            database = helper.getWritableDatabase();
        }
        return database;
    }

    private Tarea crearTarea(Cursor cursor) {
        @SuppressLint("Range")
        Tarea tarea = new Tarea(
                cursor.getInt(cursor.getColumnIndex(DBHelper.Tarea._ID)),
                cursor.getString(cursor.getColumnIndex(DBHelper.Tarea.TITULO)),
                cursor.getString(cursor.getColumnIndex(DBHelper.Tarea.DESCRIPCION)),
                cursor.getInt(cursor.getColumnIndex(DBHelper.Tarea.ESTADO)) == 1
        );
        return tarea;
    }

    public List<Tarea> listarTareas() {
        Cursor cursor = getDatabase().query(
                DBHelper.Tarea.TABLE,
                DBHelper.Tarea.COLUMNAS,
                null, null, null, null, null
        );
        List<Tarea> lista = new ArrayList<>();
        while (cursor.moveToNext()) {
            Tarea modelo = crearTarea(cursor);
            lista.add(modelo);
        }
        cursor.close();
        return lista;
    }

    public long modificarTarea(Tarea tarea) {
        ContentValues values = new ContentValues();
        values.put(DBHelper.Tarea.TITULO, tarea.getTitulo());
        values.put(DBHelper.Tarea.DESCRIPCION, tarea.getDescripcion());
        values.put(DBHelper.Tarea.ESTADO, tarea.isEstado() ? 1 : 0); //en esta linea isEstado esta marcado como error

        if (tarea.get_id() != null) {
            return getDatabase().update(
                    DBHelper.Tarea.TABLE,
                    values,
                    "_id = ?",
                    new String[]{tarea.get_id().toString()}
            );
        }
        return getDatabase().insert(DBHelper.Tarea.TABLE, null, values);
    }

    public boolean eliminarTarea(int id) {
        return getDatabase().delete(
                DBHelper.Tarea.TABLE,
                "_id = ?",
                new String[]{Integer.toString(id)}
        ) > 0;
    }

    public Tarea buscarTareaPorID(int id) {
        Cursor cursor = getDatabase().query(
                DBHelper.Tarea.TABLE,
                DBHelper.Tarea.COLUMNAS,
                "_id = ?",
                new String[]{Integer.toString(id)},
                null, null, null
        );
        if (cursor.moveToNext()) {
            Tarea model = crearTarea(cursor);
            cursor.close();
            return model;
        }
        cursor.close();
        return null;
    }

    public void cerrarDB() {
        helper.close();
        database = null;
    }
}
