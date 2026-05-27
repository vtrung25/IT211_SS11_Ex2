package com.example.ss11ex02.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - Kiểm thử quản lý tồn kho")
class ProductServiceTest {

    private ProductService productService;

    @Mock
    private ProductService.ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    // TEST CASE 1: Happy Path - Thêm số lượng hợp lệ
    @Test
    @DisplayName("TC1: Thêm số lượng hợp lệ vào sản phẩm hiện có")
    void testUpdateStockWithValidAddition() {
        // Arrange
        String productId = "PROD001";
        ProductService.Product product = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        // Act
        int newStock = productService.updateStock(productId, 5);

        // Assert
        assertThat(newStock)
                .as("Tồn kho sau khi thêm 5 từ 10 phải là 15")
                .isEqualTo(15);

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(product);
    }

    // TEST CASE 2: Happy Path - Trừ số lượng hợp lệ
    @Test
    @DisplayName("TC2: Trừ số lượng hợp lệ từ sản phẩm hiện có")
    void testUpdateStockWithValidReduction() {
        // Arrange
        String productId = "PROD002";
        ProductService.Product product = new ProductService.Product(productId, 20);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        // Act
        int newStock = productService.updateStock(productId, -8);

        // Assert
        assertThat(newStock)
                .as("Tồn kho sau khi trừ 8 từ 20 phải là 12")
                .isEqualTo(12);

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(product);
    }

    // TEST CASE 3: Unhappy Path - Trừ số lượng lớn hơn tồn kho
    @Test
    @DisplayName("TC3: Cố gắng trừ số lượng lớn hơn tồn kho hiện có")
    void testUpdateStockWithNegativeResult() {
        // Arrange
        String productId = "PROD003";
        ProductService.Product product = new ProductService.Product(productId, 5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, -10))
                .as("Phải ném IllegalStateException khi số lượng âm")
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Resulting stock would be negative");

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, never()).save(any());
    }

    // TEST CASE 4: Unhappy Path - Sản phẩm không tồn tại
    @Test
    @DisplayName("TC4: Cập nhật tồn kho cho sản phẩm không tồn tại")
    void testUpdateStockForNonExistentProduct() {
        // Arrange
        String productId = "NONEXISTENT";
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.updateStock(productId, 5))
                .as("Phải ném IllegalArgumentException khi sản phẩm không tồn tại")
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: " + productId);

        verify(productRepository, never()).save(any());
    }

    // TEST CASE 5: Kiểm tra save được gọi sau khi cập nhật hợp lệ
    @Test
    @DisplayName("TC5: Xác minh repository.save() được gọi đúng sau khi cập nhật")
    void testRepositorySaveIsCalledAfterSuccessfulUpdate() {
        // Arrange
        String productId = "PROD005";
        ProductService.Product product = new ProductService.Product(productId, 25);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        // Act
        productService.updateStock(productId, 10);

        // Assert: Verify save được gọi chính xác 1 lần với product đúng
        verify(productRepository).save(argThat(p ->
                p.getId().equals(productId) && p.getStockQuantity() == 35
        ));
    }

    // BONUS - TEST CASE 6: Cập nhật tồn kho về 0 (edge case)
    @Test
    @DisplayName("TC6 (Bonus): Cập nhật tồn kho chính xác về 0")
    void testUpdateStockToExactlyZero() {
        // Arrange
        String productId = "PROD006";
        ProductService.Product product = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        // Act
        int newStock = productService.updateStock(productId, -10);

        // Assert
        assertThat(newStock)
                .as("Tồn kho có thể về 0, nhưng không âm")
                .isZero();

        verify(productRepository, times(1)).save(product);
    }
}