package com.example.apirest.controllers;

import com.example.apirest.controllers.dto.BarberoDTO;
import com.example.apirest.persistence.entities.Barbero;
import com.example.apirest.services.BarberoService;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BarberoControllerTest {

    @Mock
    private BarberoService barberoService;

    @InjectMocks
    private BarberoController barberoController;

    @Test
    void listarBarberosReturnsMappedBarbers() {
        when(barberoService.listarBarberos()).thenReturn(List.of(
                new Barbero(1L, "Luis", "3001234567", "Corte"),
                new Barbero(2L, "Carlos", "3007654321", "Barba")
        ));

        ResponseEntity<List<BarberoDTO>> response = barberoController.listarBarberos();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(List.of(
                new BarberoDTO(1L, "Luis", "3001234567", "Corte"),
                new BarberoDTO(2L, "Carlos", "3007654321", "Barba")
        ), response.getBody());
        verify(barberoService).listarBarberos();
    }

    @Test
    void buscarBarberoPorIdReturnsBarberWhenFound() {
        when(barberoService.buscarBarberoPorId(1L))
                .thenReturn(Optional.of(new Barbero(1L, "Luis", "3001234567", "Corte")));

        ResponseEntity<BarberoDTO> response = barberoController.buscarBarberoPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new BarberoDTO(1L, "Luis", "3001234567", "Corte"), response.getBody());
        verify(barberoService).buscarBarberoPorId(1L);
    }

    @Test
    void buscarBarberoPorIdReturnsNotFoundWhenMissing() {
        when(barberoService.buscarBarberoPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<BarberoDTO> response = barberoController.buscarBarberoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void guardarBarberoReturnsCreatedBarber() {
        BarberoDTO request = new BarberoDTO(null, "Luis", "3001234567", "Corte");
        when(barberoService.existeTelefono("3001234567")).thenReturn(false);
        when(barberoService.guardarBarbero(any(Barbero.class)))
                .thenReturn(new Barbero(1L, "Luis", "3001234567", "Corte"));

        ResponseEntity<?> response = barberoController.guardarBarbero(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(new BarberoDTO(1L, "Luis", "3001234567", "Corte"), response.getBody());

        ArgumentCaptor<Barbero> barberoCaptor = ArgumentCaptor.forClass(Barbero.class);
        verify(barberoService).guardarBarbero(barberoCaptor.capture());
        assertEquals(new Barbero(null, "Luis", "3001234567", "Corte"), barberoCaptor.getValue());
    }

    @Test
    void guardarBarberoReturnsConflictForDuplicatePhone() {
        BarberoDTO request = new BarberoDTO(null, "Luis", "3001234567", "Corte");
        when(barberoService.existeTelefono("3001234567")).thenReturn(true);

        ResponseEntity<?> response = barberoController.guardarBarbero(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El número de teléfono ya se encuentra registrado.", response.getBody());
        verify(barberoService, never()).guardarBarbero(any(Barbero.class));
    }

    @Test
    void actualizarBarberoReturnsUpdatedBarber() {
        BarberoDTO request = new BarberoDTO(null, "Luis Alberto", "3001234567", "Barba");
        when(barberoService.existeTelefonoEnOtroBarbero("3001234567", 1L)).thenReturn(false);
        when(barberoService.actualizarBarbero(eq(1L), any(Barbero.class)))
                .thenReturn(new Barbero(1L, "Luis Alberto", "3001234567", "Barba"));

        ResponseEntity<?> response = barberoController.actualizarBarbero(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new BarberoDTO(1L, "Luis Alberto", "3001234567", "Barba"), response.getBody());
        verify(barberoService).actualizarBarbero(1L,
                new Barbero(1L, "Luis Alberto", "3001234567", "Barba"));
    }

    @Test
    void actualizarBarberoReturnsConflictWhenPhoneBelongsToAnotherBarber() {
        BarberoDTO request = new BarberoDTO(null, "Luis", "3001234567", "Corte");
        when(barberoService.existeTelefonoEnOtroBarbero("3001234567", 1L)).thenReturn(true);

        ResponseEntity<?> response = barberoController.actualizarBarbero(1L, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El número de teléfono ya está asociado a otro barbero.", response.getBody());
        verify(barberoService, never()).actualizarBarbero(anyLong(), any(Barbero.class));
    }

    @Test
    void actualizarBarberoReturnsNotFoundWhenServiceThrows() {
        BarberoDTO request = new BarberoDTO(null, "Luis", "3001234567", "Corte");
        when(barberoService.existeTelefonoEnOtroBarbero("3001234567", 1L)).thenReturn(false);
        when(barberoService.actualizarBarbero(eq(1L), any(Barbero.class)))
                .thenThrow(new RuntimeException("Barbero no encontrado"));

        ResponseEntity<?> response = barberoController.actualizarBarbero(1L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Error: No se encontró el barbero que intenta actualizar.", response.getBody());
    }

    @Test
    void eliminarBarberoReturnsNoContentWhenBarberExists() {
        when(barberoService.buscarBarberoPorId(1L))
                .thenReturn(Optional.of(new Barbero(1L, "Luis", "3001234567", "Corte")));

        ResponseEntity<Void> response = barberoController.eliminarBarbero(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(barberoService).eliminarBarbero(1L);
    }

    @Test
    void eliminarBarberoReturnsNotFoundWhenBarberDoesNotExist() {
        when(barberoService.buscarBarberoPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = barberoController.eliminarBarbero(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(barberoService, never()).eliminarBarbero(anyLong());
    }
}
