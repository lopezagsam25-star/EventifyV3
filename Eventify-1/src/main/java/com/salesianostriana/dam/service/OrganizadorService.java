package com.salesianostriana.dam.service;

import com.salesianostriana.dam.model.Organizador;
import com.salesianostriana.dam.repository.OrganizadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizadorService {
    
    private final OrganizadorRepository organizadorRepository;
    
    public List<Organizador> findAll() {
        return organizadorRepository.findAll();
    }
    
    public Organizador findById(Long id) {
        return organizadorRepository.findById(id).orElse(null);
    }
    
    public Organizador save(Organizador organizador) {
        return organizadorRepository.save(organizador);
    }
    
    public Organizador update(Long id, Organizador organizador) {
        Organizador existing = findById(id);
        if (existing != null) {
            existing.setNombre(organizador.getNombre());
            existing.setEmail(organizador.getEmail());
            existing.setAreaResponsable(organizador.getAreaResponsable());
            return organizadorRepository.save(existing);
        }
        return null;
    }
    
    public void deleteById(Long id) {
        organizadorRepository.deleteById(id);
    }
    
    public List<Organizador> findOrganizadoresConMasEventos() {
        return organizadorRepository.findOrganizadoresConMasEventos();
    }
}