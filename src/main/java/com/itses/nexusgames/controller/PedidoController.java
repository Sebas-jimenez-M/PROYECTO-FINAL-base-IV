package com.itses.nexusgames.controller;

import com.itses.nexusgames.dto.PedidoFormDTO;
import com.itses.nexusgames.model.Pedido;
import com.itses.nexusgames.service.ClienteService;
import com.itses.nexusgames.service.PedidoService;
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
 * Controlador MVC para la gestión de órdenes de compra y sus ítems embebidos.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private static final List<String> ESTADOS_PEDIDO = List.of(
            "PENDIENTE", "PROCESANDO", "ENVIADO", "ENTREGADO", "CANCELADO");

    private static final List<String> METODOS_PAGO = List.of(
            "Tarjeta de Crédito", "Tarjeta de Débito", "PayPal", "Transferencia SPEI");

    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final VideojuegoService videojuegoService;

    public PedidoController(
            PedidoService pedidoService,
            ClienteService clienteService,
            VideojuegoService videojuegoService) {
        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
        this.videojuegoService = videojuegoService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String email,
            Model model) {

        model.addAttribute("pedidos", pedidoService.filtrar(estado, email));
        model.addAttribute("estados", ESTADOS_PEDIDO);
        model.addAttribute("estadoSeleccionado", estado != null ? estado : "");
        model.addAttribute("email", email != null ? email : "");
        return "pedidos/lista";
    }

    @GetMapping("/{id}")
    public String verDetalle(
            @PathVariable String id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("pedido", pedidoService.buscarPorId(id));
            model.addAttribute("estados", ESTADOS_PEDIDO);
            return "pedidos/detalle";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/pedidos";
        }
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        PedidoFormDTO form = new PedidoFormDTO();
        form.getItems().add(new PedidoFormDTO.ItemFormDTO("", 1));
        cargarCatalogosFormulario(model, form);
        return "pedidos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("pedidoForm") PedidoFormDTO pedidoForm,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            cargarCatalogosFormulario(model, pedidoForm);
            return "pedidos/formulario";
        }
        try {
            Pedido creado = pedidoService.crearDesdeFormulario(pedidoForm);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Pedido registrado exitosamente para " + creado.getClienteNombre()
                            + " (Total: $" + String.format("%.2f", creado.getTotal()) + ").");
            return "redirect:/pedidos/" + creado.getId();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            cargarCatalogosFormulario(model, pedidoForm);
            model.addAttribute("mensajeError", ex.getMessage());
            return "pedidos/formulario";
        }
    }

    @PostMapping("/{id}/estado")
    public String actualizarEstado(
            @PathVariable String id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {
        try {
            Pedido actualizado = pedidoService.actualizarEstado(id, estado);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Estado del pedido actualizado a " + actualizado.getEstado() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.eliminar(id);
            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Pedido eliminado y stock restaurado en el catálogo.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/pedidos";
    }

    private void cargarCatalogosFormulario(Model model, PedidoFormDTO form) {
        if (form.getItems().isEmpty()) {
            form.getItems().add(new PedidoFormDTO.ItemFormDTO("", 1));
        }
        model.addAttribute("pedidoForm", form);
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("videojuegos", videojuegoService.listarTodos());
        model.addAttribute("metodosPago", METODOS_PAGO);
        model.addAttribute("estados", ESTADOS_PEDIDO);
    }
}
