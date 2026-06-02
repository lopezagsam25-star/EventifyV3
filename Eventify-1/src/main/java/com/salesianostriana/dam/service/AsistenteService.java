package com.salesianostriana.dam.service;

import com.salesianostriana.dam.exception.EmailInvalidoException;
import com.salesianostriana.dam.model.Asistente;
import com.salesianostriana.dam.repository.AsistenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AsistenteService {
    
    private final AsistenteRepository asistenteRepository;
    
    public List<Asistente> findAll() {
        return asistenteRepository.findAll();
    }
    
    public Asistente findById(Long id) {
        return asistenteRepository.findById(id).orElse(null);
    }
    
    public Asistente save(Asistente asistente) {
        if (asistenteRepository.existsByEmail(asistente.getEmail())) {
            throw new EmailInvalidoException("Ya existe un asistente con el email: " + asistente.getEmail());
        }
        return asistenteRepository.save(asistente);
    }
    
    public Asistente update(Long id, Asistente asistente) {
        Asistente existing = findById(id);
        if (existing != null) {
            if (!existing.getEmail().equals(asistente.getEmail()) && 
                asistenteRepository.existsByEmail(asistente.getEmail())) {
                throw new EmailInvalidoException("Ya existe un asistente con el email: " + asistente.getEmail());
            }
            existing.setNombre(asistente.getNombre());
            existing.setEmail(asistente.getEmail());
            existing.setTelefono(asistente.getTelefono());
            return asistenteRepository.save(existing);
        }
        return null;
    }
    
    public void deleteById(Long id) {
        asistenteRepository.deleteById(id);
    }
}