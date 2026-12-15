package com.example.apirest.controllers;

import com.example.apirest.controllers.dto.ClienteDTO;
import com.example.apirest.persistence.entities.Cliente;
import com.example.apirest.services.ClienteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    @Test
    void listarClientesReturnsMappedClients() {
        when(clienteService.listarClientes()).thenReturn(List.of(
                new Cliente(1L, "Ana", "3001234567", "ana@example.com"),
                new Cliente(2L, "Luis", "3007654321", "luis@example.com")
        ));

        ResponseEntity<List<ClienteDTO>> response = clienteController.listarClientes();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(new ClienteDTO(1L, "Ana", "3001234567", "ana@example.com"),
                response.getBody().get(0));
        assertEquals(new ClienteDTO(2L, "Luis", "3007654321", "luis@example.com"),
                response.getBody().get(1));
        verify(clienteService).listarClientes();
    }

    @Test
    void buscarClientePorIdReturnsClientWhenFound() {
        when(clienteService.buscarClientePorId(1L))
                .thenReturn(Optional.of(new Cliente(1L, "Ana", "3001234567", "ana@example.com")));

        ResponseEntity<ClienteDTO> response = clienteController.buscarClientePorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ClienteDTO(1L, "Ana", "3001234567", "ana@example.com"), response.getBody());
        verify(clienteService).buscarClientePorId(1L);
    }

    @Test
    void buscarClientePorIdReturnsNotFoundWhenMissing() {
        when(clienteService.buscarClientePorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<ClienteDTO> response = clienteController.buscarClientePorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void guardarClienteReturnsCreatedClient() {
        ClienteDTO request = new ClienteDTO(null, "Ana", "3001234567", "ana@example.com");
        when(clienteService.existeCorreo("ana@example.com")).thenReturn(false);
        when(clienteService.guardarCliente(any(Cliente.class)))
                .thenReturn(new Cliente(1L, "Ana", "3001234567", "ana@example.com"));

        ResponseEntity<?> response = clienteController.guardarCliente(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(new ClienteDTO(1L, "Ana", "3001234567", "ana@example.com"), response.getBody());
        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteService).guardarCliente(clienteCaptor.capture());
        assertEquals(new Cliente(null, "Ana", "3001234567", "ana@example.com"), clienteCaptor.getValue());
    }

    @Test
    void guardarClienteReturnsConflictForDuplicateEmail() {
        ClienteDTO request = new ClienteDTO(null, "Ana", "3001234567", "ana@example.com");
        when(clienteService.existeCorreo("ana@example.com")).thenReturn(true);

        ResponseEntity<?> response = clienteController.guardarCliente(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El correo electrónico ya se encuentra registrado.", response.getBody());
        verify(clienteService, never()).guardarCliente(any(Cliente.class));
    }

    @Test
    void actualizarClienteReturnsUpdatedClient() {
        ClienteDTO request = new ClienteDTO(null, "Ana Maria", "3001234567", "ana@example.com");
        when(clienteService.existeCorreoEnOtroCliente("ana@example.com", 1L)).thenReturn(false);
        when(clienteService.actualizarCliente(eq(1L), any(Cliente.class)))
                .thenReturn(new Cliente(1L, "Ana Maria", "3001234567", "ana@example.com"));

        ResponseEntity<?> response = clienteController.actualizarCliente(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ClienteDTO(1L, "Ana Maria", "3001234567", "ana@example.com"), response.getBody());
        verify(clienteService).actualizarCliente(1L,
                new Cliente(1L, "Ana Maria", "3001234567", "ana@example.com"));
    }

    @Test
    void actualizarClienteReturnsConflictWhenEmailBelongsToAnotherClient() {
        ClienteDTO request = new ClienteDTO(null, "Ana", "3001234567", "ana@example.com");
        when(clienteService.existeCorreoEnOtroCliente("ana@example.com", 1L)).thenReturn(true);

        ResponseEntity<?> response = clienteController.actualizarCliente(1L, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El correo electrónico ya está asociado a otro cliente.", response.getBody());
        verify(clienteService, never()).actualizarCliente(anyLong(), any(Cliente.class));
    }

    @Test
    void actualizarClienteReturnsNotFoundWhenServiceThrows() {
        ClienteDTO request = new ClienteDTO(null, "Ana", "3001234567", "ana@example.com");
        when(clienteService.existeCorreoEnOtroCliente("ana@example.com", 1L)).thenReturn(false);
        when(clienteService.actualizarCliente(eq(1L), any(Cliente.class)))
                .thenThrow(new RuntimeException("Cliente no encontrado"));

        ResponseEntity<?> response = clienteController.actualizarCliente(1L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Error: No se encontró el cliente que intenta actualizar.", response.getBody());
    }

    @Test
    void eliminarClienteReturnsNoContentWhenClientExists() {
        when(clienteService.buscarClientePorId(1L))
                .thenReturn(Optional.of(new Cliente(1L, "Ana", "3001234567", "ana@example.com")));

        ResponseEntity<Void> response = clienteController.eliminarCliente(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(clienteService).eliminarCliente(1L);
    }

    @Test
    void eliminarClienteReturnsNotFoundWhenClientDoesNotExist() {
        when(clienteService.buscarClientePorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = clienteController.eliminarCliente(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(clienteService, never()).eliminarCliente(anyLong());
    }
}
