package com.itses.nexusgames.repository;

import com.itses.nexusgames.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio MongoDB para la colección {@code pedidos}.
 */
@Repository
public interface PedidoRepository extends MongoRepository<Pedido, String> {

    /**
     * Filtra pedidos por estado exacto.
     */
    @Query("{ 'estado': ?0 }")
    List<Pedido> buscarPorEstado(String estado);

    /**
     * Filtra pedidos por correo electrónico del cliente (insensible a mayúsculas).
     */
    @Query("{ 'clienteEmail': { '$regex': ?0, '$options': 'i' } }")
    List<Pedido> buscarPorClienteEmail(String email);

    /**
     * Filtra pedidos combinando estado y correo electrónico del cliente.
     */
    @Query("{ 'estado': ?0, 'clienteEmail': { '$regex': ?1, '$options': 'i' } }")
    List<Pedido> buscarPorEstadoYClienteEmail(String estado, String email);

    List<Pedido> findAllByOrderByFechaPedidoDesc();
}
