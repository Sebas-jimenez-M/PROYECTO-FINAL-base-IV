package com.itses.nexusgames.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Subdocumento embebido dentro de {@link Pedido} que detalla un videojuego adquirido.
 */
public class ItemPedido {

    @NotBlank(message = "El identificador del videojuego es obligatorio")
    private String videojuegoId;

    private String titulo;

    private String plataforma;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    private Double precioUnitario;

    private Double subtotal;

    public ItemPedido() {
    }

    public ItemPedido(
            String videojuegoId,
            String titulo,
            String plataforma,
            Integer cantidad,
            Double precioUnitario,
            Double subtotal) {
        this.videojuegoId = videojuegoId;
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public String getVideojuegoId() {
        return videojuegoId;
    }

    public void setVideojuegoId(String videojuegoId) {
        this.videojuegoId = videojuegoId;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }
}
