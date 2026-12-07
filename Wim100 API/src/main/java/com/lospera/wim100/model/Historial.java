package com.lospera.wim100.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "historial")
public class Historial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "postulante_id")
    private Postulante postulante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccionHistorial accion;

    protected Historial() {}

    public Historial(Postulante postulante, Usuario usuario, LocalDate fecha, AccionHistorial accion) {
        this.postulante = postulante;
        this.usuario = usuario;
        this.fecha = fecha;
        this.accion = accion;
    }

    public Long getId() { return id; }
    public Postulante getPostulante() { return postulante; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getFecha() { return fecha; }
    public AccionHistorial getAccion() { return accion; }
}
