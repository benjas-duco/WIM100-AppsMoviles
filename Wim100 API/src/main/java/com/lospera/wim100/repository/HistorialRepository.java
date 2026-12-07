package com.lospera.wim100.repository;

import com.lospera.wim100.model.Historial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialRepository extends JpaRepository<Historial, Long> {
    List<Historial> findAllByOrderByFechaDescIdDesc();
    List<Historial> findByPostulanteIdOrderByFechaDescIdDesc(Long postulanteId);
    void deleteByPostulanteId(Long postulanteId);
}
