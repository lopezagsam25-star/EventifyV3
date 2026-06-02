package com.salesianostriana.dam.repository;

import com.salesianostriana.dam.model.Organizador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrganizadorRepository extends JpaRepository<Organizador, Long> {
    
    // Consulta compleja 3: Organizadores con más eventos coordinados
    @Query("SELECT o FROM Organizador o ORDER BY SIZE(o.eventos) DESC")
    List<Organizador> findOrganizadoresConMasEventos();
}