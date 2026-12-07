package com.lospera.wim100.service;

import com.lospera.wim100.model.Criterio;
import com.lospera.wim100.repository.CriterioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CriterioService {

    private final CriterioRepository repo;

    public CriterioService(CriterioRepository repo) {
        this.repo = repo;
    }

    public List<Criterio> listar() {
        return repo.findAll();
    }

    public Criterio obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Criterio no encontrado"));
    }

    public Criterio crear(Criterio c) {
        c.setId(null);
        return repo.save(c);
    }

    public Criterio actualizar(Long id, Criterio datos) {
        Criterio c = obtener(id);
        c.setDefinicion(datos.getDefinicion());
        c.setPuntos(datos.getPuntos());
        return repo.save(c);
    }

    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }
}
