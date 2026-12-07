package com.lospera.wim100.service;

import com.lospera.wim100.model.*;
import com.lospera.wim100.repository.HistorialRepository;
import com.lospera.wim100.repository.PostulanteRepository;
import com.lospera.wim100.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostulanteService {

    private final PostulanteRepository postulanteRepo;
    private final UsuarioRepository usuarioRepo;
    private final HistorialRepository historialRepo;
    private final HistorialService historialService;

    public PostulanteService(PostulanteRepository postulanteRepo, UsuarioRepository usuarioRepo,
                             HistorialRepository historialRepo, HistorialService historialService) {
        this.postulanteRepo = postulanteRepo;
        this.usuarioRepo = usuarioRepo;
        this.historialRepo = historialRepo;
        this.historialService = historialService;
    }

    @Transactional(readOnly = true)
    public List<Postulante> listar(EstadoPostulante estado) {
        return estado == null ? postulanteRepo.findAll() : postulanteRepo.findByEstado(estado);
    }

    @Transactional(readOnly = true)
    public Postulante obtener(Long id) {
        return postulanteRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postulante no encontrado"));
    }

    @Transactional
    public Postulante crear(Postulante datos, UUID usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        datos.setId(null);
        datos.setEstado(EstadoPostulante.PENDIENTE);
        datos.setFechaIngreso(LocalDate.now());
        Postulante guardado = postulanteRepo.save(datos);
        historialService.registrar(guardado, usuario, AccionHistorial.AGREGADO);
        return guardado;
    }

    /** Actualiza los datos editables. El estado y la fecha de ingreso no se tocan aquí. */
    @Transactional
    public Postulante actualizar(Long id, Postulante datos) {
        Postulante p = obtener(id);
        p.setNombre(datos.getNombre());
        p.setEdad(datos.getEdad());
        p.setDescripcion(datos.getDescripcion());
        p.setTelefono(datos.getTelefono());
        p.setCorreo(datos.getCorreo());
        p.setComuna(datos.getComuna());
        p.setNivelIngles(datos.getNivelIngles());
        p.setFotoUrl(datos.getFotoUrl());
        p.getEstudios().clear();
        if (datos.getEstudios() != null) {
            p.getEstudios().addAll(new ArrayList<>(datos.getEstudios()));
        }
        return postulanteRepo.save(p);
    }

    @Transactional
    public Postulante cambiarEstado(Long id, EstadoPostulante nuevoEstado, UUID usuarioId) {
        if (nuevoEstado != EstadoPostulante.APROBADO && nuevoEstado != EstadoPostulante.RECHAZADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser APROBADO o RECHAZADO");
        }
        Usuario usuario = buscarUsuario(usuarioId);
        Postulante p = obtener(id);
        p.setEstado(nuevoEstado);
        historialService.registrar(p, usuario,
                nuevoEstado == EstadoPostulante.APROBADO ? AccionHistorial.APROBADO : AccionHistorial.NO_APROBADO);
        return postulanteRepo.save(p);
    }

    @Transactional
    public void eliminar(Long id) {
        Postulante p = obtener(id);
        historialRepo.deleteByPostulanteId(id);
        postulanteRepo.delete(p);
    }

    private Usuario buscarUsuario(UUID usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta usuarioId");
        }
        return usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}
