package com.example.apirest.controllers;

import com.example.apirest.controllers.dto.ServicioDTO;
import com.example.apirest.persistence.entities.Servicio;
import com.example.apirest.services.ServicioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioControllerTest {

    @Mock
    private ServicioService servicioService;

    @InjectMocks
    private ServicioController servicioController;

    @Test
    void listarServiciosReturnsMappedServices() {
        when(servicioService.listarServicios()).thenReturn(List.of(
                new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00")),
                new Servicio(2L, "Barba", "Perfilado de barba", new BigDecimal("15.50"))
        ));

        ResponseEntity<List<ServicioDTO>> response = servicioController.listarServicios();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(List.of(
                new ServicioDTO(1L, "Corte", "Corte clásico", new BigDecimal("25.00")),
                new ServicioDTO(2L, "Barba", "Perfilado de barba", new BigDecimal("15.50"))
        ), response.getBody());
        verify(servicioService).listarServicios();
    }

    @Test
    void buscarServicioPorIdReturnsServiceWhenFound() {
        Servicio servicio = new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioService.buscarServicioPorId(1L)).thenReturn(Optional.of(servicio));

        ResponseEntity<ServicioDTO> response = servicioController.buscarServicioPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ServicioDTO(1L, "Corte", "Corte clásico", new BigDecimal("25.00")),
                response.getBody());
        verify(servicioService).buscarServicioPorId(1L);
    }

    @Test
    void buscarServicioPorIdReturnsNotFoundWhenMissing() {
        when(servicioService.buscarServicioPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<ServicioDTO> response = servicioController.buscarServicioPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void guardarServicioReturnsCreatedService() {
        ServicioDTO request = new ServicioDTO(null, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioService.existeNombre("Corte")).thenReturn(false);
        when(servicioService.guardarServicio(any(Servicio.class)))
                .thenReturn(new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00")));

        ResponseEntity<?> response = servicioController.guardarServicio(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(new ServicioDTO(1L, "Corte", "Corte clásico", new BigDecimal("25.00")),
                response.getBody());

        ArgumentCaptor<Servicio> servicioCaptor = ArgumentCaptor.forClass(Servicio.class);
        verify(servicioService).guardarServicio(servicioCaptor.capture());
        assertEquals(new Servicio(null, "Corte", "Corte clásico", new BigDecimal("25.00")),
                servicioCaptor.getValue());
    }

    @Test
    void guardarServicioReturnsConflictForDuplicateName() {
        ServicioDTO request = new ServicioDTO(null, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioService.existeNombre("Corte")).thenReturn(true);

        ResponseEntity<?> response = servicioController.guardarServicio(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El nombre del servicio ya se encuentra registrado.", response.getBody());
        verify(servicioService, never()).guardarServicio(any(Servicio.class));
    }

    @Test
    void actualizarServicioReturnsUpdatedService() {
        ServicioDTO request = new ServicioDTO(null, "Corte premium", "Corte y lavado", new BigDecimal("35.00"));
        when(servicioService.existeNombreEnOtroServicio("Corte premium", 1L)).thenReturn(false);
        when(servicioService.actualizarServicio(eq(1L), any(Servicio.class)))
                .thenReturn(new Servicio(1L, "Corte premium", "Corte y lavado", new BigDecimal("35.00")));

        ResponseEntity<?> response = servicioController.actualizarServicio(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new ServicioDTO(1L, "Corte premium", "Corte y lavado", new BigDecimal("35.00")),
                response.getBody());
        verify(servicioService).actualizarServicio(1L,
                new Servicio(1L, "Corte premium", "Corte y lavado", new BigDecimal("35.00")));
    }

    @Test
    void actualizarServicioReturnsConflictWhenNameBelongsToAnotherService() {
        ServicioDTO request = new ServicioDTO(null, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioService.existeNombreEnOtroServicio("Corte", 1L)).thenReturn(true);

        ResponseEntity<?> response = servicioController.actualizarServicio(1L, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Error: El nombre del servicio ya está asociado a otro servicio.", response.getBody());
        verify(servicioService, never()).actualizarServicio(anyLong(), any(Servicio.class));
    }

    @Test
    void actualizarServicioReturnsNotFoundWhenServiceThrows() {
        ServicioDTO request = new ServicioDTO(null, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioService.existeNombreEnOtroServicio("Corte", 1L)).thenReturn(false);
        when(servicioService.actualizarServicio(eq(1L), any(Servicio.class)))
                .thenThrow(new RuntimeException("Servicio no encontrado"));

        ResponseEntity<?> response = servicioController.actualizarServicio(1L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Error: No se encontró el servicio que intenta actualizar.", response.getBody());
    }

    @Test
    void eliminarServicioReturnsNoContentWhenServiceExists() {
        when(servicioService.buscarServicioPorId(1L))
                .thenReturn(Optional.of(new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00"))));

        ResponseEntity<Void> response = servicioController.eliminarServicio(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(servicioService).eliminarServicio(1L);
    }

    @Test
    void eliminarServicioReturnsNotFoundWhenServiceDoesNotExist() {
        when(servicioService.buscarServicioPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = servicioController.eliminarServicio(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(servicioService, never()).eliminarServicio(anyLong());
    }
}
