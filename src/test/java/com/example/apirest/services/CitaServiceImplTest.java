package com.example.apirest.services;

import com.example.apirest.persistence.entities.Barbero;
import com.example.apirest.persistence.entities.Cita;
import com.example.apirest.persistence.entities.Cliente;
import com.example.apirest.persistence.entities.Servicio;
import com.example.apirest.persistence.repositories.BarberoJpaRepository;
import com.example.apirest.persistence.repositories.CitaJpaRepository;
import com.example.apirest.persistence.repositories.ClienteJpaRepository;
import com.example.apirest.persistence.repositories.ServicioJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaJpaRepository citaRepository;

    @Mock
    private ClienteJpaRepository clienteRepository;

    @Mock
    private BarberoJpaRepository barberoRepository;

    @Mock
    private ServicioJpaRepository servicioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Cliente cliente;
    private Barbero barbero;
    private Servicio servicio;

    @BeforeEach
    void setUp() {
        cliente = new Cliente(10L, "Ana", "3001234567", "ana@example.com");
        barbero = new Barbero(20L, "Luis", "3007654321", "Corte");
        servicio = new Servicio(30L, "Corte", "Corte clásico", new BigDecimal("25.00"));
    }

    @Test
    void listarCitasReturnsRepositoryResults() {
        List<Cita> citas = List.of(cita());
        when(citaRepository.findAll()).thenReturn(citas);

        assertSame(citas, citaService.listarCitas());
        verify(citaRepository).findAll();
    }

    @Test
    void buscarCitaPorIdReturnsRepositoryResult() {
        Cita cita = cita();
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita));

        assertEquals(Optional.of(cita), citaService.buscarCitaPorId(1L));
        verify(citaRepository).findById(1L);
    }

    @Test
    void guardarCitaAssociatesRelatedEntitiesAndSaves() {
        Cita cita = new Cita(null, LocalDateTime.of(2026, 12, 13, 10, 30), "Pendiente",
                null, null, null);
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.of(barbero));
        when(servicioRepository.findById(30L)).thenReturn(Optional.of(servicio));
        when(citaRepository.save(cita)).thenReturn(cita);

        Cita result = citaService.guardarCita(cita, 10L, 20L, 30L);

        assertSame(cita, result);
        assertSame(cliente, cita.getCliente());
        assertSame(barbero, cita.getBarbero());
        assertSame(servicio, cita.getServicio());
        verify(citaRepository).save(cita);
    }

    @Test
    void guardarCitaThrowsWhenClientDoesNotExist() {
        when(clienteRepository.findById(10L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.guardarCita(new Cita(), 10L, 20L, 30L));

        assertEquals("Cliente no encontrado", exception.getMessage());
        verifyNoInteractions(barberoRepository, servicioRepository, citaRepository);
    }

    @Test
    void guardarCitaThrowsWhenBarberDoesNotExist() {
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.guardarCita(new Cita(), 10L, 20L, 30L));

        assertEquals("Barbero no encontrado", exception.getMessage());
        verifyNoInteractions(servicioRepository, citaRepository);
    }

    @Test
    void guardarCitaThrowsWhenServiceDoesNotExist() {
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.of(barbero));
        when(servicioRepository.findById(30L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.guardarCita(new Cita(), 10L, 20L, 30L));

        assertEquals("Servicio no encontrado", exception.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void actualizarCitaUpdatesAppointmentAndAssociations() {
        Cita existing = cita();
        LocalDateTime newDate = LocalDateTime.of(2026, 12, 14, 11, 0);
        Cita update = new Cita(null, newDate, "Confirmada", null, null, null);
        when(citaRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.of(barbero));
        when(servicioRepository.findById(30L)).thenReturn(Optional.of(servicio));
        when(citaRepository.save(existing)).thenReturn(existing);

        Cita result = citaService.actualizarCita(1L, update, 10L, 20L, 30L);

        assertSame(existing, result);
        assertEquals(newDate, existing.getFechaHora());
        assertEquals("Confirmada", existing.getEstado());
        assertSame(cliente, existing.getCliente());
        assertSame(barbero, existing.getBarbero());
        assertSame(servicio, existing.getServicio());
        verify(citaRepository).save(existing);
    }

    @Test
    void actualizarCitaThrowsWhenAppointmentDoesNotExist() {
        when(citaRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.actualizarCita(99L, new Cita(), 10L, 20L, 30L));

        assertEquals("Cita no encontrada", exception.getMessage());
        verifyNoInteractions(clienteRepository, barberoRepository, servicioRepository);
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void actualizarCitaThrowsWhenClientDoesNotExist() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita()));
        when(clienteRepository.findById(10L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.actualizarCita(1L, new Cita(), 10L, 20L, 30L));

        assertEquals("Cliente no encontrado", exception.getMessage());
        verifyNoInteractions(barberoRepository, servicioRepository);
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void actualizarCitaThrowsWhenBarberDoesNotExist() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita()));
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.actualizarCita(1L, new Cita(), 10L, 20L, 30L));

        assertEquals("Barbero no encontrado", exception.getMessage());
        verifyNoInteractions(servicioRepository);
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void actualizarCitaThrowsWhenServiceDoesNotExist() {
        when(citaRepository.findById(1L)).thenReturn(Optional.of(cita()));
        when(clienteRepository.findById(10L)).thenReturn(Optional.of(cliente));
        when(barberoRepository.findById(20L)).thenReturn(Optional.of(barbero));
        when(servicioRepository.findById(30L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> citaService.actualizarCita(1L, new Cita(), 10L, 20L, 30L));

        assertEquals("Servicio no encontrado", exception.getMessage());
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void eliminarCitaDelegatesToRepository() {
        citaService.eliminarCita(1L);

        verify(citaRepository).deleteById(1L);
    }

    private Cita cita() {
        return new Cita(1L, LocalDateTime.of(2026, 12, 13, 10, 30), "Pendiente",
                cliente, barbero, servicio);
    }
}
