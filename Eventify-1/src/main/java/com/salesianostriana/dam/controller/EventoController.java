package com.salesianostriana.dam.controller;

import com.salesianostriana.dam.model.Evento;
import com.salesianostriana.dam.service.EventoService;
import com.salesianostriana.dam.service.OrganizadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/evento")
@RequiredArgsConstructor
public class EventoController {
    
    private final EventoService eventoService;
    private final OrganizadorService organizadorService;
    
    @GetMapping("/lista")
    public String list(Model model) {
        model.addAttribute("eventos", eventoService.findAll());
        return "evento/list";
    }
    
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("evento", new Evento());
        model.addAttribute("organizadores", organizadorService.findAll());
        return "evento/form";
    }
    
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Evento evento,
                          @RequestParam Long organizadorId,
                          BindingResult result,
                          Model model,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("organizadores", organizadorService.findAll());
            return "evento/form";
        }
        eventoService.save(evento, organizadorId);
        flash.addFlashAttribute("success", "Evento guardado correctamente");
        return "redirect:/evento/lista";
    }
    
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("evento", eventoService.findById(id));
        model.addAttribute("organizadores", organizadorService.findAll());
        return "evento/form";
    }
    
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute Evento evento,
                             @RequestParam Long organizadorId,
                             BindingResult result,
                             Model model,
                             RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("organizadores", organizadorService.findAll());
            return "evento/form";
        }
        eventoService.update(id, evento, organizadorId);
        flash.addFlashAttribute("success", "Evento actualizado correctamente");
        return "redirect:/evento/lista";
    }
    
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        eventoService.deleteById(id);
        flash.addFlashAttribute("success", "Evento eliminado correctamente");
        return "redirect:/evento/lista";
    }
    
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("evento", eventoService.findById(id));
        return "evento/view";
    }
    
    @GetMapping("/api/evento/{id}/precio")
    @ResponseBody
	public ResponseEntity<Map<String, Object>> getPrecioEvento(@PathVariable Long id) {
        Evento evento = eventoService.findById(id);
        Map<String, Object> response = new HashMap<>();
        if (evento != null) {
            response.put("precio", evento.getPrecioEntrada());
            return ResponseEntity.ok(response);
        } else {
            response.put("error", "Evento no encontrado");
            return ResponseEntity.notFound().build();
        }
    }
    
}