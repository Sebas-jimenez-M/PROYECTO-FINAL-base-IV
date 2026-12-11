package com.itses.nexusgames.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidad que representa un videojuego en la colección {@code videojuegos}.
 * El índice de texto sobre {@code titulo} y {@code desarrollador} se gestiona en {@code database/init-mongo.js}.
 */
@Document(collection = "videojuegos")
@CompoundIndex(
        name = "idx_videojuegos_genero_plataforma_precio",
        def = "{'genero': 1, 'plataforma': 1, 'precio': 1}"
)
public class Videojuego {

    @Id
    private String id;

    @NotBlank(message = "El código SKU es obligatorio")
    @Indexed(unique = true, name = "idx_videojuegos_codigo_sku_unique")
    private String codigoSku;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotBlank(message = "El género es obligatorio")
    private String genero;

    @NotBlank(message = "La plataforma es obligatoria")
    private String plataforma;

    @NotBlank(message = "El desarrollador es obligatorio")
    private String desarrollador;

    @NotNull(message = "El año de lanzamiento es obligatorio")
    @Min(value = 1970, message = "El año debe ser mayor o igual a 1970")
    @Max(value = 2100, message = "El año no puede exceder 2100")
    private Integer anioLanzamiento;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private Double precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @NotBlank(message = "La clasificación ESRB es obligatoria")
    private String clasificacionEsrb;

    private String imagenUrl;

    public Videojuego() {
    }

    public Videojuego(
            String id,
            String codigoSku,
            String titulo,
            String genero,
            String plataforma,
            String desarrollador,
            Integer anioLanzamiento,
            Double precio,
            Integer stock,
            String clasificacionEsrb,
            String imagenUrl) {
        this.id = id;
        this.codigoSku = codigoSku;
        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.desarrollador = desarrollador;
        this.anioLanzamiento = anioLanzamiento;
        this.precio = precio;
        this.stock = stock;
        this.clasificacionEsrb = clasificacionEsrb;
        this.imagenUrl = imagenUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigoSku() {
        return codigoSku;
    }

    public void setCodigoSku(String codigoSku) {
        this.codigoSku = codigoSku;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public String getDesarrollador() {
        return desarrollador;
    }

    public void setDesarrollador(String desarrollador) {
        this.desarrollador = desarrollador;
    }

    public Integer getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(Integer anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getClasificacionEsrb() {
        return clasificacionEsrb;
    }

    public void setClasificacionEsrb(String clasificacionEsrb) {
        this.clasificacionEsrb = clasificacionEsrb;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
