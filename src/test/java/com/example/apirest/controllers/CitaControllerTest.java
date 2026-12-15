package com.example.apirest.controllers;

import com.example.apirest.controllers.dto.CitaDTO;
import com.example.apirest.persistence.entities.Barbero;
import com.example.apirest.persistence.entities.Cita;
import com.example.apirest.persistence.entities.Cliente;
import com.example.apirest.persistence.entities.Servicio;
import com.example.apirest.services.CitaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaControllerTest {

    @Mock
    private CitaService citaService;

    @InjectMocks
    private CitaController citaController;

    @Test
    void listarCitasReturnsMappedAppointments() {
        when(citaService.listarCitas()).thenReturn(List.of(cita(1L), cita(2L)));

        ResponseEntity<List<CitaDTO>> response = citaController.listarCitas();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(List.of(dto(1L), dto(2L)), response.getBody());
        verify(citaService).listarCitas();
    }

    @Test
    void buscarCitaPorIdReturnsAppointmentWhenFound() {
        when(citaService.buscarCitaPorId(1L)).thenReturn(Optional.of(cita(1L)));

        ResponseEntity<CitaDTO> response = citaController.buscarCitaPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto(1L), response.getBody());
        verify(citaService).buscarCitaPorId(1L);
    }

    @Test
    void buscarCitaPorIdReturnsNotFoundWhenMissing() {
        when(citaService.buscarCitaPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<CitaDTO> response = citaController.buscarCitaPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void guardarCitaCreatesAppointmentAndReturnsCreatedResponse() {
        CitaDTO request = new CitaDTO(null, FECHA_HORA, "Pendiente", 10L, 20L, 30L);
        when(citaService.guardarCita(any(Cita.class), eq(10L), eq(20L), eq(30L)))
                .thenReturn(cita(1L));

        ResponseEntity<CitaDTO> response = citaController.guardarCita(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(dto(1L), response.getBody());

        ArgumentCaptor<Cita> citaCaptor = ArgumentCaptor.forClass(Cita.class);
        verify(citaService).guardarCita(citaCaptor.capture(), eq(10L), eq(20L), eq(30L));
        assertEquals(FECHA_HORA, citaCaptor.getValue().getFechaHora());
        assertEquals("Pendiente", citaCaptor.getValue().getEstado());
        assertNull(citaCaptor.getValue().getId());
        assertNull(citaCaptor.getValue().getCliente());
        assertNull(citaCaptor.getValue().getBarbero());
        assertNull(citaCaptor.getValue().getServicio());
    }

    @Test
    void actualizarCitaReturnsUpdatedAppointment() {
        CitaDTO request = new CitaDTO(null, FECHA_HORA, "Confirmada", 10L, 20L, 30L);
        when(citaService.actualizarCita(eq(1L), any(Cita.class), eq(10L), eq(20L), eq(30L)))
                .thenReturn(cita(1L));

        ResponseEntity<CitaDTO> response = citaController.actualizarCita(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto(1L), response.getBody());

        ArgumentCaptor<Cita> citaCaptor = ArgumentCaptor.forClass(Cita.class);
        verify(citaService).actualizarCita(eq(1L), citaCaptor.capture(), eq(10L), eq(20L), eq(30L));
        assertEquals(FECHA_HORA, citaCaptor.getValue().getFechaHora());
        assertEquals("Confirmada", citaCaptor.getValue().getEstado());
        assertNull(citaCaptor.getValue().getId());
    }

    @Test
    void actualizarCitaReturnsNotFoundWhenServiceThrows() {
        CitaDTO request = new CitaDTO(null, FECHA_HORA, "Confirmada", 10L, 20L, 30L);
        when(citaService.actualizarCita(eq(99L), any(Cita.class), eq(10L), eq(20L), eq(30L)))
                .thenThrow(new RuntimeException("Cita no encontrada"));

        ResponseEntity<CitaDTO> response = citaController.actualizarCita(99L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void eliminarCitaReturnsNoContentWhenAppointmentExists() {
        when(citaService.buscarCitaPorId(1L)).thenReturn(Optional.of(cita(1L)));

        ResponseEntity<Void> response = citaController.eliminarCita(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(citaService).eliminarCita(1L);
    }

    @Test
    void eliminarCitaReturnsNotFoundWhenAppointmentDoesNotExist() {
        when(citaService.buscarCitaPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = citaController.eliminarCita(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(citaService, never()).eliminarCita(anyLong());
    }

    private static final LocalDateTime FECHA_HORA = LocalDateTime.of(2026, 12, 13, 10, 30);

    private static Cita cita(Long id) {
        return new Cita(
                id,
                FECHA_HORA,
                "Pendiente",
                new Cliente(10L, "Ana", "3001234567", "ana@example.com"),
                new Barbero(20L, "Luis", "3007654321", "Corte"),
                new Servicio(30L, "Corte", "Corte clásico", new BigDecimal("25.00"))
        );
    }

    private static CitaDTO dto(Long id) {
        return new CitaDTO(id, FECHA_HORA, "Pendiente", 10L, 20L, 30L);
    }
}
