package com.lospera.wim100.controller;

import com.lospera.wim100.dto.CambioEstadoRequest;
import com.lospera.wim100.model.EstadoPostulante;
import com.lospera.wim100.model.Postulante;
import com.lospera.wim100.service.PostulanteService;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/postulantes")
public class PostulanteController {

    private final PostulanteService service;

    public PostulanteController(PostulanteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Postulante> listar(@RequestParam(required = false) EstadoPostulante estado) {
        return service.listar(estado);
    }

    @GetMapping("/{id}")
    public Postulante obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Postulante crear(@RequestBody Postulante postulante, @AuthenticationPrincipal Jwt jwt) {
        return service.crear(postulante, UUID.fromString(jwt.getSubject()));
    }

    @PutMapping("/{id}")
    public Postulante actualizar(@PathVariable Long id, @RequestBody Postulante postulante) {
        return service.actualizar(id, postulante);
    }

    @PatchMapping("/{id}/estado")
    public Postulante cambiarEstado(@PathVariable Long id, @RequestBody CambioEstadoRequest req,
                                    @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarEstado(id, req.estado(), UUID.fromString(jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
