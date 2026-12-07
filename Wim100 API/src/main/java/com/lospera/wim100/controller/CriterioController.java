package com.lospera.wim100.controller;

import com.lospera.wim100.model.Criterio;
import com.lospera.wim100.service.CriterioService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/criterios")
public class CriterioController {

    private final CriterioService service;

    public CriterioController(CriterioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Criterio> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Criterio obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Criterio crear(@RequestBody Criterio criterio) {
        return service.crear(criterio);
    }

    @PutMapping("/{id}")
    public Criterio actualizar(@PathVariable Long id, @RequestBody Criterio criterio) {
        return service.actualizar(id, criterio);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
