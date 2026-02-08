package com.rafaelperez.tiendaonline.business;

import com.rafaelperez.tiendaonline.persistenceLayer.repository.ProductRepository;
import com.rafaelperez.tiendaonline.persistenceLayer.entity.ProductEntity;
import com.rafaelperez.tiendaonline.business.service.impl.ProductServiceImpl;
import com.rafaelperez.tiendaonline.business.dto.ProductDTO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ProductServiceTest {

    // 1️⃣ Creamos el mock
    @Mock
    private ProductRepository productRepository;

    // 2️⃣ Inyectamos el mock en la clase que queremos probar
    @InjectMocks
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        // Inicializa los mocks antes de cada prueba
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetProductById_Found() {
        // Arrange → definimos qué debe devolver el mock
        ProductEntity product = new ProductEntity();
        product.setId(1L);
        product.setName("Laptop");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // Act → llamamos al método real
        ProductDTO result = productService.getProductById(1L);

        // Assert → verificamos el resultado
        assertNotNull(result);
        assertEquals("Laptop", result.getName());

        // Verificamos que el mock fue llamado una vez
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProductById_NotFound() {
        // Arrange → simulamos que no existe el producto
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert → debe lanzar excepción
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.getProductById(99L));

        assertEquals("Producto no encontrado", ex.getMessage());
    }
}
