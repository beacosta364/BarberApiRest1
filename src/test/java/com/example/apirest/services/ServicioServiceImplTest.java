package com.example.apirest.services;

import com.example.apirest.persistence.entities.Servicio;
import com.example.apirest.persistence.repositories.ServicioJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioServiceImplTest {

    @Mock
    private ServicioJpaRepository servicioRepository;

    @InjectMocks
    private ServicioServiceImpl servicioService;

    @Test
    void listarServiciosReturnsRepositoryResults() {
        List<Servicio> servicios = List.of(
                new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00")));
        when(servicioRepository.findAll()).thenReturn(servicios);

        assertSame(servicios, servicioService.listarServicios());
        verify(servicioRepository).findAll();
    }

    @Test
    void buscarServicioPorIdReturnsRepositoryResult() {
        Servicio servicio = new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));

        assertEquals(Optional.of(servicio), servicioService.buscarServicioPorId(1L));
        verify(servicioRepository).findById(1L);
    }

    @Test
    void guardarServicioDelegatesToRepository() {
        Servicio servicio = new Servicio(null, "Corte", "Corte clásico", new BigDecimal("25.00"));
        Servicio saved = new Servicio(1L, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioRepository.save(servicio)).thenReturn(saved);

        assertSame(saved, servicioService.guardarServicio(servicio));
        verify(servicioRepository).save(servicio);
    }

    @Test
    void actualizarServicioCopiesFieldsAndSavesExistingEntity() {
        Servicio existing = new Servicio(1L, "Old", "Old description", BigDecimal.ONE);
        Servicio update = new Servicio(99L, "Corte", "Corte clásico", new BigDecimal("25.00"));
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(servicioRepository.save(existing)).thenReturn(existing);

        Servicio result = servicioService.actualizarServicio(1L, update);

        assertSame(existing, result);
        assertEquals("Corte", existing.getNombre());
        assertEquals("Corte clásico", existing.getDescripcion());
        assertEquals(new BigDecimal("25.00"), existing.getPrecio());
        verify(servicioRepository).save(existing);
    }

    @Test
    void actualizarServicioThrowsWhenServiceDoesNotExist() {
        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> servicioService.actualizarServicio(99L,
                        new Servicio(99L, "Corte", "Corte clásico", new BigDecimal("25.00"))));

        assertEquals("Servicio no encontrado", exception.getMessage());
        verify(servicioRepository, never()).save(any(Servicio.class));
    }

    @Test
    void eliminarServicioDelegatesToRepository() {
        servicioService.eliminarServicio(1L);

        verify(servicioRepository).deleteById(1L);
    }

    @Test
    void existeNombreReturnsRepositoryResult() {
        when(servicioRepository.existsByNombre("Corte")).thenReturn(true);

        assertTrue(servicioService.existeNombre("Corte"));
        verify(servicioRepository).existsByNombre("Corte");
    }

    @Test
    void existeNombreEnOtroServicioReturnsRepositoryResult() {
        when(servicioRepository.existsByNombreAndIdNot("Corte", 1L)).thenReturn(true);

        assertTrue(servicioService.existeNombreEnOtroServicio("Corte", 1L));
        verify(servicioRepository).existsByNombreAndIdNot("Corte", 1L);
    }
}
