package com.itses.nexusgames.service;

import com.itses.nexusgames.dto.PedidoFormDTO;
import com.itses.nexusgames.model.Cliente;
import com.itses.nexusgames.model.ItemPedido;
import com.itses.nexusgames.model.Pedido;
import com.itses.nexusgames.model.Videojuego;
import com.itses.nexusgames.repository.ClienteRepository;
import com.itses.nexusgames.repository.PedidoRepository;
import com.itses.nexusgames.repository.VideojuegoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Servicio de gestión de {@link Pedido} con control transaccional de inventario
 * y cálculo automático de subtotales y totales.
 */
@Service
public class PedidoService {

    private static final String ESTADO_CANCELADO = "CANCELADO";

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final VideojuegoRepository videojuegoRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            VideojuegoRepository videojuegoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.videojuegoRepository = videojuegoRepository;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    public Pedido buscarPorId(String id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
    }

    public List<Pedido> filtrar(String estado, String email) {
        boolean tieneEstado = estado != null && !estado.isBlank();
        boolean tieneEmail = email != null && !email.isBlank();

        if (tieneEstado && tieneEmail) {
            return pedidoRepository.buscarPorEstadoYClienteEmail(
                    estado.trim(), Pattern.quote(email.trim()));
        }
        if (tieneEstado) {
            return pedidoRepository.buscarPorEstado(estado.trim());
        }
        if (tieneEmail) {
            return pedidoRepository.buscarPorClienteEmail(Pattern.quote(email.trim()));
        }
        return listarTodos();
    }

    public Pedido crearDesdeFormulario(PedidoFormDTO form) {
        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un videojuego.");
        }

        List<ItemPedido> items = new ArrayList<>();
        for (PedidoFormDTO.ItemFormDTO itemForm : form.getItems()) {
            if (itemForm.getVideojuegoId() == null || itemForm.getVideojuegoId().isBlank()) {
                continue;
            }
            int cantidad = itemForm.getCantidad() != null ? itemForm.getCantidad() : 0;
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad por videojuego debe ser mayor a 0.");
            }
            ItemPedido item = new ItemPedido();
            item.setVideojuegoId(itemForm.getVideojuegoId());
            item.setCantidad(cantidad);
            items.add(item);
        }

        if (items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe incluir al menos un videojuego válido.");
        }

        Pedido pedido = new Pedido();
        pedido.setClienteId(form.getClienteId());
        pedido.setMetodoPago(form.getMetodoPago());
        pedido.setEstado(form.getEstado());
        pedido.setItems(items);
        return crearPedido(pedido);
    }

    public Pedido crearPedido(Pedido pedido) {
        Cliente cliente = clienteRepository.findById(pedido.getClienteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente no encontrado con ID: " + pedido.getClienteId()));

        if (pedido.getItems() == null || pedido.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un ítem.");
        }

        Map<String, Integer> cantidadesPorJuego = consolidarCantidades(pedido.getItems());
        Map<String, Videojuego> juegosPorId = cargarVideojuegos(cantidadesPorJuego.keySet());

        String estadoFinal = (pedido.getEstado() == null || pedido.getEstado().isBlank())
                ? "PENDIENTE"
                : pedido.getEstado().trim().toUpperCase();

        if (!ESTADO_CANCELADO.equalsIgnoreCase(estadoFinal)) {
            aplicarCambioStock(cantidadesPorJuego, juegosPorId, -1);
        }

        List<ItemPedido> itemsCalculados = new ArrayList<>();
        double total = 0.0;
        for (ItemPedido entrada : pedido.getItems()) {
            Videojuego juego = juegosPorId.get(entrada.getVideojuegoId());
            double precioUnitario = juego.getPrecio();
            double subtotal = redondearDosDecimales(entrada.getCantidad() * precioUnitario);
            total = redondearDosDecimales(total + subtotal);

            itemsCalculados.add(new ItemPedido(
                    juego.getId(),
                    juego.getTitulo(),
                    juego.getPlataforma(),
                    entrada.getCantidad(),
                    precioUnitario,
                    subtotal
            ));
        }

        pedido.setClienteNombre(cliente.getNombreCompleto());
        pedido.setClienteEmail(cliente.getEmail());
        pedido.setFechaPedido(pedido.getFechaPedido() != null ? pedido.getFechaPedido() : LocalDateTime.now());
        pedido.setEstado(estadoFinal);
        pedido.setItems(itemsCalculados);
        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }

    public Pedido actualizarEstado(String id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("El nuevo estado es obligatorio.");
        }

        Pedido pedido = buscarPorId(id);
        String estadoAnterior = pedido.getEstado();
        String estadoNormalizado = nuevoEstado.trim().toUpperCase();

        if (estadoNormalizado.equalsIgnoreCase(estadoAnterior)) {
            return pedido;
        }

        boolean estabaCancelado = ESTADO_CANCELADO.equalsIgnoreCase(estadoAnterior);
        boolean seraCancelado = ESTADO_CANCELADO.equalsIgnoreCase(estadoNormalizado);

        if (!estabaCancelado && seraCancelado) {
            Map<String, Integer> cantidades = consolidarCantidades(pedido.getItems());
            Map<String, Videojuego> juegos = cargarVideojuegos(cantidades.keySet());
            aplicarCambioStock(cantidades, juegos, 1);
        } else if (estabaCancelado && !seraCancelado) {
            Map<String, Integer> cantidades = consolidarCantidades(pedido.getItems());
            Map<String, Videojuego> juegos = cargarVideojuegos(cantidades.keySet());
            aplicarCambioStock(cantidades, juegos, -1);
        }

        pedido.setEstado(estadoNormalizado);
        return pedidoRepository.save(pedido);
    }

    public void eliminar(String id) {
        Pedido pedido = buscarPorId(id);
        if (!ESTADO_CANCELADO.equalsIgnoreCase(pedido.getEstado()) && pedido.getItems() != null) {
            Map<String, Integer> cantidades = consolidarCantidades(pedido.getItems());
            Map<String, Videojuego> juegos = cargarVideojuegosSiExisten(cantidades.keySet());
            aplicarCambioStock(cantidades, juegos, 1);
        }
        pedidoRepository.delete(pedido);
    }

    private Map<String, Integer> consolidarCantidades(List<ItemPedido> items) {
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ItemPedido item : items) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new IllegalArgumentException("Cada ítem debe tener una cantidad mayor a 0.");
            }
            cantidades.merge(item.getVideojuegoId(), item.getCantidad(), Integer::sum);
        }
        return cantidades;
    }

    private Map<String, Videojuego> cargarVideojuegos(Iterable<String> ids) {
        Map<String, Videojuego> juegos = new LinkedHashMap<>();
        for (String id : ids) {
            Videojuego juego = videojuegoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Videojuego no encontrado con ID: " + id));
            juegos.put(id, juego);
        }
        return juegos;
    }

    private Map<String, Videojuego> cargarVideojuegosSiExisten(Iterable<String> ids) {
        Map<String, Videojuego> juegos = new LinkedHashMap<>();
        for (String id : ids) {
            videojuegoRepository.findById(id).ifPresent(juego -> juegos.put(id, juego));
        }
        return juegos;
    }

    private void aplicarCambioStock(
            Map<String, Integer> cantidadesPorJuego,
            Map<String, Videojuego> juegosPorId,
            int signo) {
        List<Videojuego> modificados = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : cantidadesPorJuego.entrySet()) {
            Videojuego juego = juegosPorId.get(entry.getKey());
            if (juego == null) {
                continue;
            }
            int delta = entry.getValue() * signo;
            int nuevoStock = juego.getStock() + delta;
            if (nuevoStock < 0) {
                throw new IllegalStateException(
                        "Stock insuficiente para '" + juego.getTitulo()
                                + "'. Disponible: " + juego.getStock()
                                + ", solicitado: " + entry.getValue());
            }
            juego.setStock(nuevoStock);
            modificados.add(juego);
        }
        if (!modificados.isEmpty()) {
            videojuegoRepository.saveAll(modificados);
        }
    }

    private double redondearDosDecimales(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
