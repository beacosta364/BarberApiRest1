package com.example.apirest.services;

import com.example.apirest.persistence.entities.Barbero;
import com.example.apirest.persistence.repositories.BarberoJpaRepository;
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
class BarberoServiceImplTest {

    @Mock
    private BarberoJpaRepository barberoRepository;

    @InjectMocks
    private BarberoServiceImpl barberoService;

    @Test
    void listarBarberosReturnsRepositoryResults() {
        List<Barbero> barberos = List.of(new Barbero(1L, "Luis", "3001234567", "Corte"));
        when(barberoRepository.findAll()).thenReturn(barberos);

        assertSame(barberos, barberoService.listarBarberos());
        verify(barberoRepository).findAll();
    }

    @Test
    void buscarBarberoPorIdReturnsRepositoryResult() {
        Barbero barbero = new Barbero(1L, "Luis", "3001234567", "Corte");
        when(barberoRepository.findById(1L)).thenReturn(Optional.of(barbero));

        assertEquals(Optional.of(barbero), barberoService.buscarBarberoPorId(1L));
        verify(barberoRepository).findById(1L);
    }

    @Test
    void guardarBarberoDelegatesToRepository() {
        Barbero barbero = new Barbero(null, "Luis", "3001234567", "Corte");
        Barbero saved = new Barbero(1L, "Luis", "3001234567", "Corte");
        when(barberoRepository.save(barbero)).thenReturn(saved);

        assertSame(saved, barberoService.guardarBarbero(barbero));
        verify(barberoRepository).save(barbero);
    }

    @Test
    void actualizarBarberoCopiesFieldsAndSavesExistingEntity() {
        Barbero existing = new Barbero(1L, "Old", "111", "Old specialty");
        Barbero update = new Barbero(99L, "Luis", "3001234567", "Corte");
        when(barberoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(barberoRepository.save(existing)).thenReturn(existing);

        Barbero result = barberoService.actualizarBarbero(1L, update);

        assertSame(existing, result);
        assertEquals("Luis", existing.getNombre());
        assertEquals("3001234567", existing.getTelefono());
        assertEquals("Corte", existing.getEspecialidad());
        verify(barberoRepository).save(existing);
    }

    @Test
    void actualizarBarberoThrowsWhenBarberDoesNotExist() {
        when(barberoRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> barberoService.actualizarBarbero(99L,
                        new Barbero(99L, "Luis", "3001234567", "Corte")));

        assertEquals("Barbero no encontrado", exception.getMessage());
        verify(barberoRepository, never()).save(any(Barbero.class));
    }

    @Test
    void eliminarBarberoDelegatesToRepository() {
        barberoService.eliminarBarbero(1L);

        verify(barberoRepository).deleteById(1L);
    }

    @Test
    void existeTelefonoReturnsRepositoryResult() {
        when(barberoRepository.existsByTelefono("3001234567")).thenReturn(true);

        assertTrue(barberoService.existeTelefono("3001234567"));
        verify(barberoRepository).existsByTelefono("3001234567");
    }

    @Test
    void existeTelefonoEnOtroBarberoReturnsRepositoryResult() {
        when(barberoRepository.existsByTelefonoAndIdNot("3001234567", 1L)).thenReturn(true);

        assertTrue(barberoService.existeTelefonoEnOtroBarbero("3001234567", 1L));
        verify(barberoRepository).existsByTelefonoAndIdNot("3001234567", 1L);
    }
}
