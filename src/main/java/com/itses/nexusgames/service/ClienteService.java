package com.itses.nexusgames.service;

import com.itses.nexusgames.model.Cliente;
import com.itses.nexusgames.repository.ClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Servicio de lógica de negocio y CRUD para la gestión de {@link Cliente}.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll(Sort.by(Sort.Direction.ASC, "nombreCompleto"));
    }

    public Cliente buscarPorId(String id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado con ID: " + id));
    }

    public Cliente guardar(Cliente cliente) {
        String emailNormalizado = cliente.getEmail().trim().toLowerCase();
        cliente.setEmail(emailNormalizado);
        if (clienteRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el email: " + emailNormalizado);
        }
        if (cliente.getFechaRegistro() == null) {
            cliente.setFechaRegistro(LocalDateTime.now());
        }
        return clienteRepository.save(cliente);
    }

    public Cliente actualizar(String id, Cliente actualizado) {
        Cliente existente = buscarPorId(id);
        String emailNormalizado = actualizado.getEmail().trim().toLowerCase();

        clienteRepository.findByEmailIgnoreCase(emailNormalizado)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new IllegalArgumentException("Ya existe otro cliente registrado con el email: " + emailNormalizado);
                });

        existente.setNombreCompleto(actualizado.getNombreCompleto().trim());
        existente.setEmail(emailNormalizado);
        existente.setTelefono(actualizado.getTelefono().trim());
        existente.setGamerTag(actualizado.getGamerTag().trim());
        existente.setCiudad(actualizado.getCiudad().trim());
        if (actualizado.getFechaRegistro() != null) {
            existente.setFechaRegistro(actualizado.getFechaRegistro());
        }

        return clienteRepository.save(existente);
    }

    public void eliminar(String id) {
        Cliente existente = buscarPorId(id);
        clienteRepository.delete(existente);
    }

    public List<Cliente> buscarPorGamerTagONombre(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        return clienteRepository.buscarPorGamerTagONombre(Pattern.quote(texto.trim()));
    }

    public List<Cliente> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return listarTodos();
        }
        return clienteRepository.buscarPorEmailRegex(Pattern.quote(email.trim()));
    }
}
