package com.itses.nexusgames.controller;

import com.itses.nexusgames.model.Cliente;
import com.itses.nexusgames.service.ClienteService;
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
 * Controlador MVC para la administración de clientes gamers.
 */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String email,
            Model model) {

        List<Cliente> clientes;
        if (q != null && !q.isBlank()) {
            clientes = clienteService.buscarPorGamerTagONombre(q);
        } else if (email != null && !email.isBlank()) {
            clientes = clienteService.buscarPorEmail(email);
        } else {
            clientes = clienteService.listarTodos();
        }

        model.addAttribute("clientes", clientes);
        model.addAttribute("q", q != null ? q : "");
        model.addAttribute("email", email != null ? email : "");
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("esEdicion", false);
        return "clientes/formulario";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("cliente", clienteService.buscarPorId(id));
            model.addAttribute("esEdicion", true);
            return "clientes/formulario";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/clientes";
        }
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("cliente") Cliente cliente,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("esEdicion", false);
            return "clientes/formulario";
        }
        try {
            clienteService.guardar(cliente);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Cliente '" + cliente.getNombreCompleto() + "' registrado correctamente.");
            return "redirect:/clientes";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("esEdicion", false);
            model.addAttribute("mensajeError", ex.getMessage());
            return "clientes/formulario";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(
            @PathVariable String id,
            @Valid @ModelAttribute("cliente") Cliente cliente,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            cliente.setId(id);
            model.addAttribute("esEdicion", true);
            return "clientes/formulario";
        }
        try {
            Cliente actualizado = clienteService.actualizar(id, cliente);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Cliente '" + actualizado.getNombreCompleto() + "' actualizado correctamente.");
            return "redirect:/clientes";
        } catch (IllegalArgumentException ex) {
            cliente.setId(id);
            model.addAttribute("esEdicion", true);
            model.addAttribute("mensajeError", ex.getMessage());
            return "clientes/formulario";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Cliente eliminado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/clientes";
    }
}
