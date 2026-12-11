package com.itses.nexusgames.service;

import com.itses.nexusgames.model.Videojuego;
import com.itses.nexusgames.repository.VideojuegoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Servicio de lógica de negocio y CRUD para el catálogo de {@link Videojuego}.
 */
@Service
public class VideojuegoService {

    private final VideojuegoRepository videojuegoRepository;

    public VideojuegoService(VideojuegoRepository videojuegoRepository) {
        this.videojuegoRepository = videojuegoRepository;
    }

    public List<Videojuego> listarTodos() {
        return videojuegoRepository.findAll(Sort.by(Sort.Direction.ASC, "titulo"));
    }

    public Videojuego buscarPorId(String id) {
        return videojuegoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Videojuego no encontrado con ID: " + id));
    }

    public Videojuego guardar(Videojuego videojuego) {
        String skuNormalizado = videojuego.getCodigoSku().trim().toUpperCase();
        videojuego.setCodigoSku(skuNormalizado);
        if (videojuegoRepository.existsByCodigoSku(skuNormalizado)) {
            throw new IllegalArgumentException("Ya existe un videojuego con el SKU: " + skuNormalizado);
        }
        return videojuegoRepository.save(videojuego);
    }

    public Videojuego actualizar(String id, Videojuego actualizado) {
        Videojuego existente = buscarPorId(id);
        String skuNormalizado = actualizado.getCodigoSku().trim().toUpperCase();

        videojuegoRepository.findByCodigoSku(skuNormalizado)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException("Ya existe otro videojuego con el SKU: " + skuNormalizado);
                });

        existente.setCodigoSku(skuNormalizado);
        existente.setTitulo(actualizado.getTitulo().trim());
        existente.setGenero(actualizado.getGenero().trim());
        existente.setPlataforma(actualizado.getPlataforma().trim());
        existente.setDesarrollador(actualizado.getDesarrollador().trim());
        existente.setAnioLanzamiento(actualizado.getAnioLanzamiento());
        existente.setPrecio(actualizado.getPrecio());
        existente.setStock(actualizado.getStock());
        existente.setClasificacionEsrb(actualizado.getClasificacionEsrb().trim());
        existente.setImagenUrl(actualizado.getImagenUrl());

        return videojuegoRepository.save(existente);
    }

    public void eliminar(String id) {
        Videojuego existente = buscarPorId(id);
        videojuegoRepository.delete(existente);
    }

    public List<Videojuego> buscarPorTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        return videojuegoRepository.buscarPorTituloODesarrollador(Pattern.quote(texto.trim()));
    }

    public List<Videojuego> filtrarPorPlataformaYRangoPrecio(String plataforma, Double precioMin, Double precioMax) {
        double min = precioMin != null ? precioMin : 0.0;
        double max = precioMax != null ? precioMax : 999999.99;
        return videojuegoRepository.buscarPorPlataformaYRangoPrecio(plataforma, min, max);
    }

    public List<Videojuego> obtenerAlertasStockBajo(Integer umbral) {
        int limite = umbral != null && umbral >= 0 ? umbral : 5;
        return videojuegoRepository.buscarConStockBajo(limite);
    }

    public List<Videojuego> buscarDisponiblesPorGenero(String genero) {
        if (genero == null || genero.isBlank()) {
            return listarTodos();
        }
        return videojuegoRepository.buscarDisponiblesPorGenero(genero);
    }

    public List<String> listarGeneros() {
        return listarTodos().stream()
                .map(Videojuego::getGenero)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> listarPlataformas() {
        return listarTodos().stream()
                .map(Videojuego::getPlataforma)
                .distinct()
                .sorted()
                .toList();
    }
}
