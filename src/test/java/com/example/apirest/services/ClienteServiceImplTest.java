package com.example.apirest.services;

import com.example.apirest.persistence.entities.Cliente;
import com.example.apirest.persistence.repositories.ClienteJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteJpaRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    void listarClientesReturnsRepositoryResults() {
        List<Cliente> clientes = List.of(new Cliente(1L, "Ana", "3001234567", "ana@example.com"));
        when(clienteRepository.findAll()).thenReturn(clientes);

        assertSame(clientes, clienteService.listarClientes());
        verify(clienteRepository).findAll();
    }

    @Test
    void buscarClientePorIdReturnsRepositoryResult() {
        Cliente cliente = new Cliente(1L, "Ana", "3001234567", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        assertEquals(Optional.of(cliente), clienteService.buscarClientePorId(1L));
        verify(clienteRepository).findById(1L);
    }

    @Test
    void guardarClienteDelegatesToRepository() {
        Cliente cliente = new Cliente(null, "Ana", "3001234567", "ana@example.com");
        Cliente saved = new Cliente(1L, "Ana", "3001234567", "ana@example.com");
        when(clienteRepository.save(cliente)).thenReturn(saved);

        assertSame(saved, clienteService.guardarCliente(cliente));
        verify(clienteRepository).save(cliente);
    }

    @Test
    void actualizarClienteCopiesFieldsAndSavesExistingEntity() {
        Cliente existing = new Cliente(1L, "Old", "111", "old@example.com");
        Cliente update = new Cliente(99L, "Ana", "3001234567", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clienteRepository.save(existing)).thenReturn(existing);

        Cliente result = clienteService.actualizarCliente(1L, update);

        assertSame(existing, result);
        assertEquals("Ana", existing.getNombre());
        assertEquals("3001234567", existing.getTelefono());
        assertEquals("ana@example.com", existing.getCorreo());
        verify(clienteRepository).save(existing);
    }

    @Test
    void actualizarClienteThrowsWhenClientDoesNotExist() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clienteService.actualizarCliente(99L,
                        new Cliente(99L, "Ana", "3001234567", "ana@example.com")));

        assertEquals("Cliente no encontrado", exception.getMessage());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void eliminarClienteDelegatesToRepository() {
        clienteService.eliminarCliente(1L);

        verify(clienteRepository).deleteById(1L);
    }

    @Test
    void existeCorreoReturnsRepositoryResult() {
        when(clienteRepository.existsByCorreo("ana@example.com")).thenReturn(true);

        assertTrue(clienteService.existeCorreo("ana@example.com"));
        verify(clienteRepository).existsByCorreo("ana@example.com");
    }

    @Test
    void existeCorreoEnOtroClienteReturnsRepositoryResult() {
        when(clienteRepository.existsByCorreoAndIdNot("ana@example.com", 1L)).thenReturn(true);

        assertTrue(clienteService.existeCorreoEnOtroCliente("ana@example.com", 1L));
        verify(clienteRepository).existsByCorreoAndIdNot("ana@example.com", 1L);
    }
}
