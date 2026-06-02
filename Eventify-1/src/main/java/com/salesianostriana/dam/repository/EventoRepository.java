package com.salesianostriana.dam.repository;

import com.salesianostriana.dam.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    
    // Consulta compleja 1: Eventos con mayor número de inscripciones
    @Query("SELECT e FROM Evento e ORDER BY SIZE(e.inscripciones) DESC")
    List<Evento> findEventosConMasInscripciones();
    
    // Consulta compleja 4: Eventos con aforo disponible por debajo de un umbral
    @Query("SELECT e FROM Evento e WHERE (e.aforoMaximo - SIZE(e.inscripciones)) < :umbral")
    List<Evento> findEventosConAforoDisponibleBajo(@Param("umbral") int umbral);
    
    // Eventos entre fechas
    List<Evento> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
    
    // Eventos por organizador
    List<Evento> findByOrganizadorId(Long organizadorId);
    
    @Query("SELECT e FROM Evento e WHERE e.aforoMaximo > SIZE(e.inscripciones)")
    List<Evento> findEventosConAforoDisponible();
}