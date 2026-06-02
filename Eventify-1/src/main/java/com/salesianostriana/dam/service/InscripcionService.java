package com.salesianostriana.dam.service;

import com.salesianostriana.dam.exception.EventoCompletoException;
import com.salesianostriana.dam.exception.InscripcionDuplicadaException;
import com.salesianostriana.dam.model.*;
import com.salesianostriana.dam.repository.InscripcionEventoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InscripcionService {

    private final InscripcionEventoRepository inscripcionRepository;
    private final EventoService eventoService;
    private final AsistenteService asistenteService;

    public List<InscripcionEvento> findAll() {
        return inscripcionRepository.findAll();
    }

    public InscripcionEvento findById(Long id) {
        return inscripcionRepository.findById(id).orElse(null);
    }

    @Transactional
    public InscripcionEvento inscribir(Long eventoId, Long asistenteId, Double descuento, String observaciones) {
        Evento evento = eventoService.findById(eventoId);
        Asistente asistente = asistenteService.findById(asistenteId);

        if (evento == null || asistente == null) {
            log.error("Evento o asistente no encontrado: eventoId={}, asistenteId={}", eventoId, asistenteId);
            throw new IllegalArgumentException("Evento o asistente no válido");
        }

        // 1. Control de inscripción duplicada activa
        boolean duplicada = inscripcionRepository.existsByEventoAndAsistenteAndEstadoNot(evento, asistente, EstadoInscripcion.CANCELADA);
        if (duplicada) {
            log.warn("Intento de inscripción duplicada: evento={}, asistente={}", evento.getNombre(), asistente.getNombre());
            throw new InscripcionDuplicadaException("El asistente ya está inscrito en este evento (inscripción activa)");
        }

        // 2. Control de aforo (solo para inscripciones confirmadas)
        long confirmadas = inscripcionRepository.countByEventoAndEstado(evento, EstadoInscripcion.CONFIRMADA);
        if (confirmadas >= evento.getAforoMaximo()) {
            log.warn("Aforo completo para evento: {}, aforo={}, confirmadas={}", evento.getNombre(), evento.getAforoMaximo(), confirmadas);
            throw new EventoCompletoException("El evento ha alcanzado su aforo máximo (" + evento.getAforoMaximo() + ")");
        }

        // 3. Cálculo importe final
        double descuentoAplicado = (descuento != null && descuento > 0) ? descuento : 0;
        double importeFinal = evento.getPrecioEntrada() - descuentoAplicado;
        if (importeFinal < 0) importeFinal = 0;

        // 4. Crear inscripción
        InscripcionEvento inscripcion = InscripcionEvento.builder()
                .fechaInscripcion(LocalDateTime.now())
                .estado(EstadoInscripcion.CONFIRMADA)   // Por defecto confirmada (puede cambiarse)
                .importePagado(importeFinal)
                .observaciones(observaciones)
                .evento(evento)
                .asistente(asistente)
                .build();

        InscripcionEvento saved = inscripcionRepository.save(inscripcion);
        log.info("Inscripción guardada con id: {}", saved.getId());
        return saved;
    }

    @Transactional
    public InscripcionEvento actualizarEstado(Long id, EstadoInscripcion nuevoEstado) {
        InscripcionEvento inscripcion = findById(id);
        if (inscripcion != null) {
            // Si se intenta confirmar, verificar aforo nuevamente
            if (nuevoEstado == EstadoInscripcion.CONFIRMADA) {
                Evento evento = inscripcion.getEvento();
                long confirmadas = inscripcionRepository.countByEventoAndEstado(evento, EstadoInscripcion.CONFIRMADA);
                if (confirmadas >= evento.getAforoMaximo()) {
                    throw new EventoCompletoException("No se puede confirmar: aforo completo");
                }
            }
            inscripcion.setEstado(nuevoEstado);
            return inscripcionRepository.save(inscripcion);
        }
        return null;
    }

    public void deleteById(Long id) {
        inscripcionRepository.deleteById(id);
    }

    public List<Asistente> findAsistentesInscritosEntreFechas(LocalDateTime inicio, LocalDateTime fin) {
        return inscripcionRepository.findAsistentesInscritosEntreFechas(inicio, fin);
    }

    public List<InscripcionEvento> findByEventoId(Long eventoId) {
        return inscripcionRepository.findByEventoId(eventoId);
    }
}