package org.iesvdm.service;

import org.iesvdm.config.DatabaseConnection;
import org.iesvdm.model.Product;
import org.iesvdm.model.Sale;
import org.iesvdm.model.SaleLine;
import org.iesvdm.repository.ProductRepository;
import org.iesvdm.repository.SaleRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class SaleService {

    private final ProductRepository productRepository = new ProductRepository();
    private final SaleRepository saleRepository = new SaleRepository();
    private final DatabaseConnection databaseConnection = DatabaseConnection.getInstance();

    public long createSale(List<SaleLine> lines) throws SQLException {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos una línea de venta.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (SaleLine line : lines) {
            if (line.getQuantity() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }
            if (line.getUnitPrice() == null || line.getUnitPrice().signum() < 0) {
                throw new IllegalArgumentException("El precio unitario no puede ser negativo.");
            }
            if (line.getLineTotal() == null || line.getLineTotal().signum() < 0) {
                throw new IllegalArgumentException("El total de línea no puede ser negativo.");
            }
            subtotal = subtotal.add(line.getLineTotal());
        }

        BigDecimal tax = subtotal.multiply(new BigDecimal("0.21")).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal total = subtotal.add(tax);

        Sale sale = new Sale();
        sale.setSaleDate(LocalDateTime.now());
        sale.setSubtotal(subtotal);
        sale.setTax(tax);
        sale.setTotal(total);

        try (Connection conn = databaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long saleId = saleRepository.saveSale(conn, sale);
                if (saleId < 0) {
                    conn.rollback();
                    return -1;
                }
                for (SaleLine line : lines) {
                    Product product = productRepository.findById(conn, line.getProductId());
                    if (product == null) {
                        conn.rollback();
                        throw new IllegalArgumentException("Producto no encontrado: id=" + line.getProductId());
                    }
                    int remainingStock = product.getStock() - line.getQuantity();
                    if (remainingStock < 0) {
                        conn.rollback();
                        throw new IllegalArgumentException("Stock insuficiente para el producto " + product.getCode());
                    }
                    line.setSaleId(saleId);
                    saleRepository.saveSaleLine(conn, line);
                    productRepository.updateStock(conn, product.getId(), remainingStock);
                }
                conn.commit();
                return saleId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        }
    }

    public List<Sale> getAllSales() throws SQLException {
        return saleRepository.findAllSales();
    }

    public List<SaleLine> getSaleLines(long saleId) throws SQLException {
        return saleRepository.findSaleLinesBySaleId(saleId);
    }
}
