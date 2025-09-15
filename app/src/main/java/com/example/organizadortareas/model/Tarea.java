package com.example.organizadortareas.model;

public class Tarea {
    private Integer _id;
    private String titulo;
    private String descripcion;
    private boolean estado;
    public Tarea(){

    }
    public Tarea(Integer _id, String titulo, String descripcion, boolean estado) {
        this._id = _id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public Integer get_id() {
        return _id;
    }

    public void set_id(Integer _id) {
        this._id = _id;
    }
    public String getTitulo(){
        return titulo;
    }
    public void setTitulo(String titulo){
        this.titulo = titulo;
    }
    public String getDescripcion(){
        return descripcion;
    }
    public void setDescripcion(String descripcion){
        this.descripcion = descripcion;
    }
    public boolean isEstado(){
        return estado;
    }
    public void setEstado(boolean estado){
        this.estado = estado;
    }
}
