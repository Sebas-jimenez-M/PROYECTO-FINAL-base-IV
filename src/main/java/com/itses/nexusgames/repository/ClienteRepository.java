package com.itses.nexusgames.repository;

import com.itses.nexusgames.model.Cliente;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio MongoDB para la colección {@code clientes}.
 */
@Repository
public interface ClienteRepository extends MongoRepository<Cliente, String> {

    /**
     * Búsqueda insensible a mayúsculas por {@code gamerTag} o {@code nombreCompleto}.
     */
    @Query("{ '$or': [ { 'gamerTag': { '$regex': ?0, '$options': 'i' } }, { 'nombreCompleto': { '$regex': ?0, '$options': 'i' } } ] }")
    List<Cliente> buscarPorGamerTagONombre(String texto);

    /**
     * Búsqueda insensible a mayúsculas por correo electrónico exacto o parcial.
     */
    @Query("{ 'email': { '$regex': ?0, '$options': 'i' } }")
    List<Cliente> buscarPorEmailRegex(String email);

    Optional<Cliente> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
