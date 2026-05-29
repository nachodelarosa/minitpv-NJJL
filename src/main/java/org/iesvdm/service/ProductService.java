package org.iesvdm.service;

import org.iesvdm.model.Product;
import org.iesvdm.repository.ProductRepository;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductRepository repository = new ProductRepository();

    public boolean registerProduct(Product product) throws SQLException {
        if (product.getCode() == null || product.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (product.getPrice() == null || product.getPrice().signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (repository.existsByCode(product.getCode())) {
            return false;
        }
        repository.save(product);
        return true;
    }

    public Product findByCode(String code) throws SQLException {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        return repository.findByCode(code);
    }

    public List<Product> listActiveProducts() throws SQLException {
        return repository.findActiveProducts();
    }

    public void updateStock(Long id, int newStock) throws SQLException {
        repository.updateStock(id, newStock);
    }
}
