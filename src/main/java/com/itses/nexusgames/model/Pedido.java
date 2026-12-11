package com.itses.nexusgames.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una orden de compra en la colección {@code pedidos},
 * con detalle de ítems embebidos.
 */
@Document(collection = "pedidos")
@CompoundIndex(
        name = "idx_pedidos_fecha_estado",
        def = "{'fechaPedido': -1, 'estado': 1}"
)
public class Pedido {

    @Id
    private String id;

    @NotBlank(message = "El cliente es obligatorio")
    private String clienteId;

    private String clienteNombre;

    private String clienteEmail;

    private LocalDateTime fechaPedido;

    @NotBlank(message = "El estado del pedido es obligatorio")
    private String estado;

    @NotBlank(message = "El método de pago es obligatorio")
    private String metodoPago;

    private Double total;

    @Valid
    @NotEmpty(message = "El pedido debe contener al menos un videojuego")
    private List<ItemPedido> items = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(
            String id,
            String clienteId,
            String clienteNombre,
            String clienteEmail,
            LocalDateTime fechaPedido,
            String estado,
            String metodoPago,
            Double total,
            List<ItemPedido> items) {
        this.id = id;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.clienteEmail = clienteEmail;
        this.fechaPedido = fechaPedido;
        this.estado = estado;
        this.metodoPago = metodoPago;
        this.total = total;
        this.items = items != null ? items : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public List<ItemPedido> getItems() {
        return items;
    }

    public void setItems(List<ItemPedido> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}
