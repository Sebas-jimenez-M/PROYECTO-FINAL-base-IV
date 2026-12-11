package com.itses.nexusgames.repository;

import com.itses.nexusgames.model.Videojuego;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio MongoDB para la colección {@code videojuegos} con consultas nativas en JSON.
 */
@Repository
public interface VideojuegoRepository extends MongoRepository<Videojuego, String> {

    /**
     * (1) Búsqueda insensible a mayúsculas por título o desarrollador usando {@code $or} y {@code $regex}.
     */
    @Query("{ '$or': [ { 'titulo': { '$regex': ?0, '$options': 'i' } }, { 'desarrollador': { '$regex': ?0, '$options': 'i' } } ] }")
    List<Videojuego> buscarPorTituloODesarrollador(String texto);

    /**
     * (2) Filtro por plataforma y rango de precio ({@code $gte}, {@code $lte}).
     */
    @Query("{ 'plataforma': ?0, 'precio': { '$gte': ?1, '$lte': ?2 } }")
    List<Videojuego> buscarPorPlataformaYRangoPrecio(String plataforma, Double precioMin, Double precioMax);

    /**
     * (3) Alerta de inventario por stock menor o igual a un umbral ({@code $lte}).
     */
    @Query("{ 'stock': { '$lte': ?0 } }")
    List<Videojuego> buscarConStockBajo(Integer umbral);

    /**
     * (4) Filtro por género con disponibilidad ({@code stock > 0}).
     */
    @Query("{ 'genero': ?0, 'stock': { '$gt': 0 } }")
    List<Videojuego> buscarDisponiblesPorGenero(String genero);

    Optional<Videojuego> findByCodigoSku(String codigoSku);

    boolean existsByCodigoSku(String codigoSku);
}
