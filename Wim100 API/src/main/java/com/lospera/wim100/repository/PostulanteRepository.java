package com.lospera.wim100.repository;

import com.lospera.wim100.model.EstadoPostulante;
import com.lospera.wim100.model.Postulante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostulanteRepository extends JpaRepository<Postulante, Long> {
    List<Postulante> findByEstado(EstadoPostulante estado);
}
