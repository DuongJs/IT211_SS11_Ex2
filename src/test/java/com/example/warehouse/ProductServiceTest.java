package com.example.warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductService.ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;
    private ProductService.Product product;
    @BeforeEach
    void setUp() {
        product = new ProductService.Product("prod1", 10);
    }
    @Test
    void whenAddValidQuantity_thenStockUpdatedSuccessfully() {
        when(productRepository.findById("prod1")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);
        int newStock = productService.updateStock("prod1", 5);
        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }
    @Test
    void whenSubtractValidQuantity_thenStockUpdatedSuccessfully() {
        when(productRepository.findById("prod1")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);
        int newStock = productService.updateStock("prod1", -3);
        assertThat(newStock).isEqualTo(7);
        assertThat(product.getStockQuantity()).isEqualTo(7);
        verify(productRepository).save(product);
    }
    @Test
    void whenSubtractMoreThanCurrentStock_thenThrowIllegalArgumentException() {
        when(productRepository.findById("prod1")).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> productService.updateStock("prod1", -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");
        assertThat(product.getStockQuantity()).isEqualTo(10);
        verify(productRepository, never()).save(any());
    }
    @Test
    void whenUpdateStockForNonExistentProduct_thenThrowIllegalArgumentException() {
        when(productRepository.findById("invalid")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.updateStock("invalid", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: invalid");
        verify(productRepository, never()).save(any());
    }
    @Test
    void verifySaveMethodCalledCorrectly() {
        when(productRepository.findById("prod1")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);
        productService.updateStock("prod1", 10);
        verify(productRepository, times(1)).save(product);
    }
}