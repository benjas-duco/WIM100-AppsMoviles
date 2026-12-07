package com.lospera.wim100.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lospera.wim100.model.AccionHistorial;
import java.time.LocalDate;

/** Misma forma que el JSON: { postulanteId, usuario, fecha, accion } */
public record HistorialDto(
        Long postulanteId,
        String usuario,
        @JsonFormat(pattern = "dd-MM-yyyy") LocalDate fecha,
        AccionHistorial accion) {}
