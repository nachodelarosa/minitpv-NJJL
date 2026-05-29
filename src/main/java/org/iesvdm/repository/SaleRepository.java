package org.iesvdm.repository;

import org.iesvdm.config.DatabaseConnection;
import org.iesvdm.model.Sale;
import org.iesvdm.model.SaleLine;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleRepository {

    private final DatabaseConnection databaseConnection = DatabaseConnection.getInstance();

    public long saveSale(Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (sale_date, subtotal, tax, total) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, java.sql.Timestamp.valueOf(sale.getSaleDate()));
            stmt.setBigDecimal(2, sale.getSubtotal());
            stmt.setBigDecimal(3, sale.getTax());
            stmt.setBigDecimal(4, sale.getTotal());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return -1;
    }

    public long saveSale(Connection conn, Sale sale) throws SQLException {
        String sql = "INSERT INTO sales (sale_date, subtotal, tax, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, java.sql.Timestamp.valueOf(sale.getSaleDate()));
            stmt.setBigDecimal(2, sale.getSubtotal());
            stmt.setBigDecimal(3, sale.getTax());
            stmt.setBigDecimal(4, sale.getTotal());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return -1;
    }

    public void saveSaleLine(SaleLine line) throws SQLException {
        String sql = "INSERT INTO sale_lines (sale_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = databaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, line.getSaleId());
            stmt.setLong(2, line.getProductId());
            stmt.setInt(3, line.getQuantity());
            stmt.setBigDecimal(4, line.getUnitPrice());
            stmt.setBigDecimal(5, line.getLineTotal());
            stmt.executeUpdate();
        }
    }

    public void saveSaleLine(Connection conn, SaleLine line) throws SQLException {
        String sql = "INSERT INTO sale_lines (sale_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, line.getSaleId());
            stmt.setLong(2, line.getProductId());
            stmt.setInt(3, line.getQuantity());
            stmt.setBigDecimal(4, line.getUnitPrice());
            stmt.setBigDecimal(5, line.getLineTotal());
            stmt.executeUpdate();
        }
    }

    public List<Sale> findAllSales() throws SQLException {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT id, sale_date, subtotal, tax, total FROM sales ORDER BY sale_date DESC";
        try (Connection conn = databaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sales.add(buildSale(rs));
            }
        }
        return sales;
    }

    public List<SaleLine> findSaleLinesBySaleId(long saleId) throws SQLException {
        List<SaleLine> lines = new ArrayList<>();
        String sql = "SELECT id, sale_id, product_id, quantity, unit_price, line_total FROM sale_lines WHERE sale_id = ?";
        try (Connection conn = databaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, saleId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SaleLine line = new SaleLine();
                    line.setId(rs.getLong("id"));
                    line.setSaleId(rs.getLong("sale_id"));
                    line.setProductId(rs.getLong("product_id"));
                    line.setQuantity(rs.getInt("quantity"));
                    line.setUnitPrice(rs.getBigDecimal("unit_price"));
                    line.setLineTotal(rs.getBigDecimal("line_total"));
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    private Sale buildSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getLong("id"));
        sale.setSaleDate(rs.getTimestamp("sale_date").toLocalDateTime());
        sale.setSubtotal(rs.getBigDecimal("subtotal"));
        sale.setTax(rs.getBigDecimal("tax"));
        sale.setTotal(rs.getBigDecimal("total"));
        return sale;
    }
}
