package com.itses.nexusgames.controller;

import com.itses.nexusgames.model.Pedido;
import com.itses.nexusgames.model.Videojuego;
import com.itses.nexusgames.service.ClienteService;
import com.itses.nexusgames.service.PedidoService;
import com.itses.nexusgames.service.VideojuegoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controlador principal para el tablero resumen de NexusGames Store.
 */
@Controller
public class HomeController {

    private final VideojuegoService videojuegoService;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    public HomeController(
            VideojuegoService videojuegoService,
            ClienteService clienteService,
            PedidoService pedidoService) {
        this.videojuegoService = videojuegoService;
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<Videojuego> videojuegos = videojuegoService.listarTodos();
        List<Videojuego> stockBajo = videojuegoService.obtenerAlertasStockBajo(5);
        List<Pedido> pedidos = pedidoService.listarTodos();

        model.addAttribute("totalVideojuegos", videojuegos.size());
        model.addAttribute("totalClientes", clienteService.listarTodos().size());
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("totalAlertasStock", stockBajo.size());
        model.addAttribute("videojuegosDestacados", videojuegos.stream().limit(6).toList());
        model.addAttribute("ultimosPedidos", pedidos.stream().limit(5).toList());
        model.addAttribute("alertasStock", stockBajo);
        return "index";
    }
}
