package com.salesianostriana.dam.controller;

import com.salesianostriana.dam.model.Organizador;
import com.salesianostriana.dam.service.OrganizadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizador")
@RequiredArgsConstructor
public class OrganizadorController {
    
    private final OrganizadorService organizadorService;
    
    @GetMapping("/lista")
    public String list(Model model) {
        model.addAttribute("organizadores", organizadorService.findAll());
        return "organizador/list";
    }
    
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("organizador", new Organizador());
        return "organizador/form";
    }
    
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Organizador organizador,
                          BindingResult result,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "organizador/form";
        }
        organizadorService.save(organizador);
        flash.addFlashAttribute("success", "Organizador guardado correctamente");
        return "redirect:/organizador/lista";
    }
    
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("organizador", organizadorService.findById(id));
        return "organizador/form";
    }
    
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute Organizador organizador,
                             BindingResult result,
                             RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "organizador/form";
        }
        organizadorService.update(id, organizador);
        flash.addFlashAttribute("success", "Organizador actualizado correctamente");
        return "redirect:/organizador/lista";
    }
    
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        organizadorService.deleteById(id);
        flash.addFlashAttribute("success", "Organizador eliminado correctamente");
        return "redirect:/organizador/lista";
    }
    
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("organizador", organizadorService.findById(id));
        return "organizador/view";
    }
}