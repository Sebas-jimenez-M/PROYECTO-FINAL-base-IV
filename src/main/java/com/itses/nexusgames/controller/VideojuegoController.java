package com.itses.nexusgames.controller;

import com.itses.nexusgames.model.Videojuego;
import com.itses.nexusgames.service.VideojuegoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador MVC para el catálogo CRUD de videojuegos y sus filtros {@code @Query} nativos.
 */
@Controller
@RequestMapping("/videojuegos")
public class VideojuegoController {

    private final VideojuegoService videojuegoService;

    public VideojuegoController(VideojuegoService videojuegoService) {
        this.videojuegoService = videojuegoService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String modo,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String plataforma,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Integer umbralStock,
            Model model) {

        List<Videojuego> videojuegos = ejecutarConsulta(
                modo, texto, plataforma, precioMin, precioMax, genero, umbralStock);

        model.addAttribute("videojuegos", videojuegos);
        model.addAttribute("generos", videojuegoService.listarGeneros());
        model.addAttribute("plataformas", videojuegoService.listarPlataformas());
        model.addAttribute("modoActivo", modo != null ? modo : "");
        model.addAttribute("texto", texto != null ? texto : "");
        model.addAttribute("plataforma", plataforma != null ? plataforma : "");
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("genero", genero != null ? genero : "");
        model.addAttribute("umbralStock", umbralStock != null ? umbralStock : 5);
        return "videojuegos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("videojuego", new Videojuego());
        model.addAttribute("esEdicion", false);
        return "videojuegos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("videojuego", videojuegoService.buscarPorId(id));
            model.addAttribute("esEdicion", true);
            return "videojuegos/formulario";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/videojuegos";
        }
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("videojuego") Videojuego videojuego,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("esEdicion", false);
            return "videojuegos/formulario";
        }
        try {
            videojuegoService.guardar(videojuego);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Videojuego '" + videojuego.getTitulo() + "' registrado correctamente.");
            return "redirect:/videojuegos";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("esEdicion", false);
            model.addAttribute("mensajeError", ex.getMessage());
            return "videojuegos/formulario";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(
            @PathVariable String id,
            @Valid @ModelAttribute("videojuego") Videojuego videojuego,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            videojuego.setId(id);
            model.addAttribute("esEdicion", true);
            return "videojuegos/formulario";
        }
        try {
            Videojuego actualizado = videojuegoService.actualizar(id, videojuego);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Videojuego '" + actualizado.getTitulo() + "' actualizado correctamente.");
            return "redirect:/videojuegos";
        } catch (IllegalArgumentException ex) {
            videojuego.setId(id);
            model.addAttribute("esEdicion", true);
            model.addAttribute("mensajeError", ex.getMessage());
            return "videojuegos/formulario";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            videojuegoService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Videojuego eliminado del catálogo.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/videojuegos";
    }

    private List<Videojuego> ejecutarConsulta(
            String modo,
            String texto,
            String plataforma,
            Double precioMin,
            Double precioMax,
            String genero,
            Integer umbralStock) {

        if ("texto".equals(modo) || (modo == null && texto != null && !texto.isBlank())) {
            return videojuegoService.buscarPorTexto(texto);
        }
        if ("precio".equals(modo) && plataforma != null && !plataforma.isBlank()) {
            return videojuegoService.filtrarPorPlataformaYRangoPrecio(plataforma, precioMin, precioMax);
        }
        if ("stock".equals(modo)) {
            return videojuegoService.obtenerAlertasStockBajo(umbralStock);
        }
        if ("genero".equals(modo) && genero != null && !genero.isBlank()) {
            return videojuegoService.buscarDisponiblesPorGenero(genero);
        }
        return videojuegoService.listarTodos();
    }
}
