package com.drcruzv.retail_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.drcruzv.retail_api.exception.ResourceNotFoundException;
import com.drcruzv.retail_api.model.Categoria;
import com.drcruzv.retail_api.model.Producto;
import com.drcruzv.retail_api.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private ProductoService productoService;

    private Producto nuevoProducto(Long categoriaId) {
        Producto producto = new Producto();
        producto.setSku("SKU-001");
        producto.setNombre("Refrigerador");
        producto.setPrecio(new BigDecimal("399990"));
        producto.setStock(10);
        Categoria categoria = new Categoria(categoriaId, "Electrohogar");
        producto.setCategoria(categoria);
        return producto;
    }

    @Test
    void listar_devuelveTodosLosProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(nuevoProducto(1L)));

        List<Producto> resultado = productoService.listar();

        assertThat(resultado).hasSize(1);
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaResourceNotFoundException() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crear_resuelveLaCategoriaYGuarda() {
        Producto producto = nuevoProducto(1L);
        Categoria categoriaPersistida = new Categoria(1L, "Electrohogar");
        when(categoriaService.buscarPorId(1L)).thenReturn(categoriaPersistida);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.crear(producto);

        assertThat(resultado.getId()).isNull();
        assertThat(resultado.getCategoria()).isEqualTo(categoriaPersistida);
        verify(categoriaService, times(1)).buscarPorId(1L);
    }

    @Test
    void crear_cuandoCategoriaNoExiste_noGuardaElProducto() {
        Producto producto = nuevoProducto(99L);
        when(categoriaService.buscarPorId(99L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

        assertThatThrownBy(() -> productoService.crear(producto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productoRepository, never()).save(any());
    }

    @Test
    void actualizar_cuandoExiste_modificaTodosLosCampos() {
        Producto existente = nuevoProducto(1L);
        existente.setId(1L);
        Categoria nuevaCategoria = new Categoria(2L, "Tecnología");
        Producto datos = nuevoProducto(2L);
        datos.setNombre("Refrigerador Inverter");
        datos.setStock(5);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(categoriaService.buscarPorId(2L)).thenReturn(nuevaCategoria);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.actualizar(1L, datos);

        assertThat(resultado.getNombre()).isEqualTo("Refrigerador Inverter");
        assertThat(resultado.getStock()).isEqualTo(5);
        assertThat(resultado.getCategoria()).isEqualTo(nuevaCategoria);
    }

    @Test
    void eliminar_cuandoExiste_borraElProducto() {
        Producto existente = nuevoProducto(1L);
        existente.setId(1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));

        productoService.eliminar(1L);

        verify(productoRepository, times(1)).delete(existente);
    }
}
