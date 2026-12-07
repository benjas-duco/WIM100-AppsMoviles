package com.lospera.wim100.controller;

import com.lospera.wim100.dto.HistorialDto;
import com.lospera.wim100.service.HistorialService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/historial")
public class HistorialController {

    private final HistorialService service;

    public HistorialController(HistorialService service) {
        this.service = service;
    }

    @GetMapping
    public List<HistorialDto> listar() {
        return service.listar();
    }

    @GetMapping("/postulante/{postulanteId}")
    public List<HistorialDto> porPostulante(@PathVariable Long postulanteId) {
        return service.listarPorPostulante(postulanteId);
    }
}
