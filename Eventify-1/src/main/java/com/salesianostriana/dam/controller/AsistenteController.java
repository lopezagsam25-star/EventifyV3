package com.salesianostriana.dam.controller;

import com.salesianostriana.dam.model.Asistente;
import com.salesianostriana.dam.service.AsistenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/asistente")
@RequiredArgsConstructor
public class AsistenteController {
    
    private final AsistenteService asistenteService;
    
    @GetMapping("/lista")
    public String list(Model model) {
        model.addAttribute("asistentes", asistenteService.findAll());
        return "asistente/list";
    }
    
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("asistente", new Asistente());
        return "asistente/form";
    }
    
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Asistente asistente, 
                          BindingResult result,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "asistente/form";
        }
        asistenteService.save(asistente);
        flash.addFlashAttribute("success", "Asistente guardado correctamente");
        return "redirect:/asistente/lista";
    }
    
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("asistente", asistenteService.findById(id));
        return "asistente/form";
    }
    
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute Asistente asistente,
                             BindingResult result,
                             RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "asistente/form";
        }
        asistenteService.update(id, asistente);
        flash.addFlashAttribute("success", "Asistente actualizado correctamente");
        return "redirect:/asistente/lista";
    }
    
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        asistenteService.deleteById(id);
        flash.addFlashAttribute("success", "Asistente eliminado correctamente");
        return "redirect:/asistente/lista";
    }
    
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("asistente", asistenteService.findById(id));
        return "asistente/view";
    }
}