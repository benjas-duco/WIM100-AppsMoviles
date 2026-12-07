package com.lospera.wim100.service;

import com.lospera.wim100.dto.HistorialDto;
import com.lospera.wim100.model.*;
import com.lospera.wim100.repository.HistorialRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistorialService {

    private final HistorialRepository repo;

    public HistorialService(HistorialRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<HistorialDto> listar() {
        return repo.findAllByOrderByFechaDescIdDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<HistorialDto> listarPorPostulante(Long postulanteId) {
        return repo.findByPostulanteIdOrderByFechaDescIdDesc(postulanteId).stream().map(this::toDto).toList();
    }

    /** Lo usa PostulanteService al agregar / aprobar / rechazar. */
    @Transactional
    public void registrar(Postulante postulante, Usuario usuario, AccionHistorial accion) {
        repo.save(new Historial(postulante, usuario, LocalDate.now(), accion));
    }

    private HistorialDto toDto(Historial h) {
        return new HistorialDto(h.getPostulante().getId(), h.getUsuario().getNombre(), h.getFecha(), h.getAccion());
    }
}
