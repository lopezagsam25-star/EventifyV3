package com.salesianostriana.dam.controller;

import com.salesianostriana.dam.service.EventoService;
import com.salesianostriana.dam.service.InscripcionService;
import com.salesianostriana.dam.service.OrganizadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final EventoService eventoService;
    private final OrganizadorService organizadorService;
    private final InscripcionService inscripcionService;  // <-- Añadir esta línea

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("eventosMasInscripciones", eventoService.findEventosConMasInscripciones());
        model.addAttribute("organizadoresMasEventos", organizadorService.findOrganizadoresConMasEventos());
        model.addAttribute("eventosConAforoDisponible", eventoService.findEventosConAforoDisponible());
        
        // Calcular total de inscripciones
        long totalInscripciones = inscripcionService.findAll().size();
        model.addAttribute("totalInscripciones", totalInscripciones);
        
        return "dashboard/index";
    }
}