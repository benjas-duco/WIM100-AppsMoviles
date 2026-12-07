package com.lospera.wim100.model;

import jakarta.persistence.*;

@Entity
@Table(name = "criterios")
public class Criterio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String definicion;

    @Column(nullable = false)
    private Integer puntos;

    public Criterio() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDefinicion() { return definicion; }
    public void setDefinicion(String definicion) { this.definicion = definicion; }
    public Integer getPuntos() { return puntos; }
    public void setPuntos(Integer puntos) { this.puntos = puntos; }
}
