package com.drcruzv.retail_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.drcruzv.retail_api.exception.ResourceNotFoundException;
import com.drcruzv.retail_api.model.Categoria;
import com.drcruzv.retail_api.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void listar_devuelveTodasLasCategorias() {
        when(categoriaRepository.findAll()).thenReturn(List.of(new Categoria(1L, "Electrohogar")));

        List<Categoria> resultado = categoriaService.listar();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Electrohogar");
    }

    @Test
    void buscarPorId_cuandoExiste_devuelveLaCategoria() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(new Categoria(1L, "Electrohogar")));

        Categoria resultado = categoriaService.buscarPorId(1L);

        assertThat(resultado.getNombre()).isEqualTo("Electrohogar");
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaResourceNotFoundException() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crear_ignoraIdEnviadoYGuarda() {
        Categoria nueva = new Categoria(50L, "Tecnología");
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria resultado = categoriaService.crear(nueva);

        assertThat(resultado.getId()).isNull();
        assertThat(resultado.getNombre()).isEqualTo("Tecnología");
    }

    @Test
    void actualizar_cuandoExiste_modificaYGuarda() {
        Categoria existente = new Categoria(1L, "Electrohogar");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria resultado = categoriaService.actualizar(1L, new Categoria(null, "Línea Blanca"));

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Línea Blanca");
    }

    @Test
    void eliminar_cuandoExiste_borraLaCategoria() {
        Categoria existente = new Categoria(1L, "Electrohogar");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));

        categoriaService.eliminar(1L);

        verify(categoriaRepository, times(1)).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaExcepcionYNoBorra() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.eliminar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(categoriaRepository, never()).delete(any());
    }
}
