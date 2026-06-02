package com.salesianostriana.dam.controller;

import com.salesianostriana.dam.exception.EventoCompletoException;
import com.salesianostriana.dam.exception.InscripcionDuplicadaException;
import com.salesianostriana.dam.model.EstadoInscripcion;
import com.salesianostriana.dam.model.Evento;
import com.salesianostriana.dam.model.InscripcionEvento;
import com.salesianostriana.dam.service.AsistenteService;
import com.salesianostriana.dam.service.EventoService;
import com.salesianostriana.dam.service.InscripcionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/inscripcion")
@RequiredArgsConstructor
@Slf4j
public class InscripcionController {

	private final InscripcionService inscripcionService;
	private final EventoService eventoService;
	private final AsistenteService asistenteService;

	@GetMapping("/lista")
	public String list(Model model) {
		model.addAttribute("inscripciones", inscripcionService.findAll());
		return "inscripcion/list";
	}

	@GetMapping("/nuevo")
	public String nuevo(Model model) {
		// CORRECCIÓN: usar findAll() en lugar del método inexistente
		model.addAttribute("eventos", eventoService.findAll());
		model.addAttribute("asistentes", asistenteService.findAll());
		return "inscripcion/form";
	}

	@PostMapping("/guardar")
	public String guardar(@RequestParam("eventoId") Long eventoId, @RequestParam("asistenteId") Long asistenteId,
			@RequestParam(value = "descuento", required = false) Double descuento,
			@RequestParam(value = "observaciones", required = false) String observaciones, RedirectAttributes flash) {
		try {
			InscripcionEvento inscripcion = inscripcionService.inscribir(eventoId, asistenteId, descuento,
					observaciones);
			flash.addFlashAttribute("success", "Inscripción realizada correctamente.");
			return "redirect:/inscripcion/exito/" + inscripcion.getId();
		} catch (InscripcionDuplicadaException | EventoCompletoException | IllegalArgumentException e) {
			log.error("Error en inscripción: {}", e.getMessage());
			// CORRECCIÓN: separar clave y valor correctamente
			flash.addFlashAttribute("error", e.getMessage());
			return "redirect:/inscripcion/nuevo";
		} catch (Exception e) {
			log.error("Error inesperado", e);
			flash.addFlashAttribute("error", "Error interno: " + e.getMessage());
			return "redirect:/inscripcion/nuevo";
		}
	}

	@GetMapping("/exito/{id}")
	public String exito(@PathVariable Long id, Model model, RedirectAttributes flash) {
		InscripcionEvento inscripcion = inscripcionService.findById(id);
		if (inscripcion == null) {
			flash.addFlashAttribute("error", "No se encontró la inscripción");
			return "redirect:/inscripcion/lista";
		}
		model.addAttribute("inscripcion", inscripcion);
		return "inscripcion/success";
	}

	// Endpoint REST para obtener precio (usado por AJAX)
	@GetMapping("/api/evento/{id}/precio")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> getPrecioEvento(@PathVariable Long id) {
		Evento evento = eventoService.findById(id);
		if (evento != null) {
			Map<String, Object> response = new HashMap<>();
			response.put("precio", evento.getPrecioEntrada());
			return ResponseEntity.ok(response);
		}
		return ResponseEntity.notFound().build();
	}

	@GetMapping("/cancelar/{id}")
	public String cancelar(@PathVariable Long id, RedirectAttributes flash) {
		inscripcionService.actualizarEstado(id, EstadoInscripcion.CANCELADA);
		flash.addFlashAttribute("success", "Inscripción cancelada");
		return "redirect:/inscripcion/lista";
	}

	@GetMapping("/confirmar/{id}")
	public String confirmar(@PathVariable Long id, RedirectAttributes flash) {
		try {
			inscripcionService.actualizarEstado(id, EstadoInscripcion.CONFIRMADA);
			flash.addFlashAttribute("success", "Inscripción confirmada");
		} catch (EventoCompletoException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/inscripcion/lista";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		inscripcionService.deleteById(id);
		flash.addFlashAttribute("success", "Inscripción eliminada");
		return "redirect:/inscripcion/lista";
	}
}