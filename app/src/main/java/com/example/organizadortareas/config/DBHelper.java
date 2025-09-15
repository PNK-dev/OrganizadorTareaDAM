package com.example.organizadortareas.config;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME  = "DB2020";
    private static final int DB_VERSION = 1;
    public DBHelper(Context context){
        super(context,DB_NAME, null, DB_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        //creamos la tabla de Usuario
        db.execSQL("create table tarea(_id integer primary key autoincrement, "
                +"titulo text not null, descripcion text not null, estado integer not null)");
        db.execSQL("insert into tarea(titulo, descripcion, estado) values('Programacion', 'Es la tareas que estoy haciendo', 1)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
    public static class Tarea{
        public static final String TABLE = "tarea";
        public static final String _ID = "_id";
        public static final String TITULO = "titulo";
        public static final String DESCRIPCION = "descripcion";
        public static final String ESTADO = "estado";
        public static final String[] COLUMNAS = new String[]{_ID, TITULO, DESCRIPCION, ESTADO};
    }
}
