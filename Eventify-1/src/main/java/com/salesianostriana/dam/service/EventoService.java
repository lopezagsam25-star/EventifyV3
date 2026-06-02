package com.salesianostriana.dam.service;

import com.salesianostriana.dam.model.Evento;
import com.salesianostriana.dam.model.Organizador;
import com.salesianostriana.dam.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {
    
    private final EventoRepository eventoRepository;
    private final OrganizadorService organizadorService;
    
    public List<Evento> findAll() {
        return eventoRepository.findAll();
    }
    
    public Evento findById(Long id) {
        return eventoRepository.findById(id).orElse(null);
    }
    
    public Evento save(Evento evento, Long organizadorId) {
        Organizador organizador = organizadorService.findById(organizadorId);
        evento.setOrganizador(organizador);
        return eventoRepository.save(evento);
    }
    
    public Evento update(Long id, Evento evento, Long organizadorId) {
        Evento existing = findById(id);
        if (existing != null) {
            Organizador organizador = organizadorService.findById(organizadorId);
            existing.setNombre(evento.getNombre());
            existing.setFecha(evento.getFecha());
            existing.setUbicacion(evento.getUbicacion());
            existing.setAforoMaximo(evento.getAforoMaximo());
            existing.setPrecioEntrada(evento.getPrecioEntrada());
            existing.setOrganizador(organizador);
            return eventoRepository.save(existing);
        }
        return null;
    }
    
    public void deleteById(Long id) {
        eventoRepository.deleteById(id);
    }
    
    public List<Evento> findEventosConMasInscripciones() {
        return eventoRepository.findEventosConMasInscripciones();
    }
    
    public List<Evento> findEventosConAforoDisponibleBajo(int umbral) {
        return eventoRepository.findEventosConAforoDisponibleBajo(umbral);
    }
    
    public List<Evento> findAllWithConfirmedInscripciones() {
        List<Evento> eventos = eventoRepository.findAll();
        // Forzar inicialización de inscripciones para evitar LazyInit en la vista
        eventos.forEach(e -> e.getInscripciones().size());
        return eventos;
    }
    
    public List<Evento> findEventosConAforoDisponible() {
        return eventoRepository.findEventosConAforoDisponible();
    }
}