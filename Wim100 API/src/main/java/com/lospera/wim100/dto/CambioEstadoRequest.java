package com.lospera.wim100.dto;

import com.lospera.wim100.model.EstadoPostulante;

/** El usuario que hace el cambio se saca del token, no del body. */
public record CambioEstadoRequest(EstadoPostulante estado) {}
