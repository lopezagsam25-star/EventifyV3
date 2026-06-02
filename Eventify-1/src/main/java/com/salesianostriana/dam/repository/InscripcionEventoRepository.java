package com.salesianostriana.dam.repository;

import com.salesianostriana.dam.model.Asistente;
import com.salesianostriana.dam.model.EstadoInscripcion;
import com.salesianostriana.dam.model.Evento;
import com.salesianostriana.dam.model.InscripcionEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface InscripcionEventoRepository extends JpaRepository<InscripcionEvento, Long> {

    // Verificar inscripción activa (no cancelada)
    boolean existsByEventoAndAsistenteAndEstadoNot(Evento evento, Asistente asistente, EstadoInscripcion estado);

    // Contar inscripciones confirmadas por evento
    long countByEventoAndEstado(Evento evento, EstadoInscripcion estado);

    // Asistentes inscritos entre dos fechas (consulta compleja)
    @Query("SELECT DISTINCT i.asistente FROM InscripcionEvento i WHERE i.fechaInscripcion BETWEEN :inicio AND :fin")
    List<Asistente> findAsistentesInscritosEntreFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // Inscripciones por evento
    List<InscripcionEvento> findByEventoId(Long eventoId);

    // Inscripciones por asistente
    List<InscripcionEvento> findByAsistenteId(Long asistenteId);
}