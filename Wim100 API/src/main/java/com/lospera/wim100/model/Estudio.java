package com.lospera.wim100.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class Estudio {

    private String institucion;
    private String titulo;
    private String anioTermino;

    public Estudio() {}

    public String getInstitucion() { return institucion; }
    public void setInstitucion(String institucion) { this.institucion = institucion; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAnioTermino() { return anioTermino; }
    public void setAnioTermino(String anioTermino) { this.anioTermino = anioTermino; }
}
