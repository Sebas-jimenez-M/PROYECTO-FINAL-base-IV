package com.itses.nexusgames.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO de formulario web para registrar o editar órdenes de compra con múltiples ítems.
 */
public class PedidoFormDTO {

    @NotBlank(message = "Debe seleccionar un cliente")
    private String clienteId;

    @NotBlank(message = "Debe seleccionar un método de pago")
    private String metodoPago;

    private String estado = "PENDIENTE";

    @Valid
    @NotEmpty(message = "Debe agregar al menos un videojuego al pedido")
    private List<ItemFormDTO> items = new ArrayList<>();

    public PedidoFormDTO() {
    }

    public PedidoFormDTO(String clienteId, String metodoPago, String estado, List<ItemFormDTO> items) {
        this.clienteId = clienteId;
        this.metodoPago = metodoPago;
        this.estado = estado != null ? estado : "PENDIENTE";
        this.items = items != null ? items : new ArrayList<>();
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<ItemFormDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemFormDTO> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    /**
     * Línea de selección de videojuego y cantidad dentro del formulario de pedido.
     */
    public static class ItemFormDTO {

        @NotBlank(message = "Debe seleccionar un videojuego")
        private String videojuegoId;

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad mínima es 1")
        private Integer cantidad = 1;

        public ItemFormDTO() {
        }

        public ItemFormDTO(String videojuegoId, Integer cantidad) {
            this.videojuegoId = videojuegoId;
            this.cantidad = cantidad;
        }

        public String getVideojuegoId() {
            return videojuegoId;
        }

        public void setVideojuegoId(String videojuegoId) {
            this.videojuegoId = videojuegoId;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
    }
}
