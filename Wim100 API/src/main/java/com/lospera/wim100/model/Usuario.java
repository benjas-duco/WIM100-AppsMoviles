package com.lospera.wim100.model;

import jakarta.persistence.*;
import java.util.UUID;


/**
 * Los usuarios vienen precargados en la BD (las empresas crean sus perfiles).
 * Solo se puede modificar la foto: el resto no tiene setters y es updatable=false.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String nombre;

    @Column(nullable = false, unique = true, updatable = false)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private RolUsuario rol;

    private String fotoUrl;

    protected Usuario() {}

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public RolUsuario getRol() { return rol; }
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
}
