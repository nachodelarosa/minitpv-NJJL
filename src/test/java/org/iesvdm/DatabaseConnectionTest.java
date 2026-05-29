package org.iesvdm;

import org.iesvdm.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Clase de prueba para verificar la conexión a la base de datos MySQL
 */
public class DatabaseConnectionTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Prueba de Conexión a Base de Datos MySQL");
        System.out.println("========================================\n");
        
        try {
            // Obtener instancia de DatabaseConnection
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            System.out.println("✓ Instancia de DatabaseConnection creada");
            
            // Obtener conexión
            Connection conn = dbConnection.getConnection();
            System.out.println("✓ Conexión obtenida\n");
            
            // Verificar si está conectado
            if (dbConnection.isConnected()) {
                System.out.println("✓ Estado: CONECTADO\n");
                
                // Probar consulta de productos
                System.out.println("--- Prueba 1: Listar Productos ---");
                testProducts(conn);
                
                // Probar consulta de ventas
                System.out.println("\n--- Prueba 2: Listar Ventas ---");
                testSales(conn);
                
                // Probar consulta de líneas de venta
                System.out.println("\n--- Prueba 3: Listar Líneas de Venta ---");
                testSaleLines(conn);
                
                System.out.println("\n========================================");
                System.out.println("✓ Todas las pruebas completadas exitosamente");
                System.out.println("========================================");
                
            } else {
                System.out.println("✗ Error: No hay conexión activa");
            }
            
            // Cerrar conexión
            dbConnection.closeConnection();
            System.out.println("✓ Conexión cerrada correctamente");
            
        } catch (Exception e) {
            System.err.println("✗ Error durante la prueba de conexión:");
            System.err.println("Tipo de error: " + e.getClass().getName());
            System.err.println("Mensaje: " + e.getMessage());
            System.out.println("\nStackTrace:");
            e.printStackTrace();
        }
    }
    
    /**
     * Prueba la tabla de productos
     */
    private static void testProducts(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            String query = "SELECT COUNT(*) as total FROM products";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                int total = rs.getInt("total");
                System.out.println("Total de productos: " + total);
            }
            
            // Listar productos
            query = "SELECT id, code, name, price, stock FROM products LIMIT 5";
            rs = stmt.executeQuery(query);
            
            System.out.println("\nProductos registrados:");
            System.out.println("ID | CODE | NAME | PRICE | STOCK");
            System.out.println("---|------|------|-------|------");
            
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f | %d\n",
                    rs.getLong("id"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getInt("stock")
                );
            }
            
            rs.close();
            stmt.close();
            System.out.println("✓ Tabla 'products' OK");
            
        } catch (Exception e) {
            System.err.println("✗ Error al consultar productos: " + e.getMessage());
        }
    }
    
    /**
     * Prueba la tabla de ventas
     */
    private static void testSales(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            String query = "SELECT COUNT(*) as total FROM sales";
            ResultSet rs = stmt.executeQuery(query);
            
            int total = 0;
            if (rs.next()) {
                total = rs.getInt("total");
                System.out.println("Total de ventas registradas: " + total);
            }

            if (total > 0) {
                query = "SELECT id, sale_date, total FROM sales LIMIT 5";
                rs = stmt.executeQuery(query);
                
                System.out.println("\nÚltimas ventas:");
                System.out.println("ID | SALE_DATE | TOTAL");
                System.out.println("---|-----------|------");
                
                while (rs.next()) {
                    System.out.printf("%d | %s | %.2f\n",
                        rs.getLong("id"),
                        rs.getTimestamp("sale_date"),
                        rs.getBigDecimal("total")
                    );
                }
            }
            
            rs.close();
            stmt.close();
            System.out.println("✓ Tabla 'sales' OK");
            
        } catch (Exception e) {
            System.err.println("✗ Error al consultar ventas: " + e.getMessage());
        }
    }
    
    /**
     * Prueba la tabla de líneas de venta
     */
    private static void testSaleLines(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            String query = "SELECT COUNT(*) as total FROM sale_lines";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                int total = rs.getInt("total");
                System.out.println("Total de líneas de venta: " + total);
            }
            
            rs.close();
            stmt.close();
            System.out.println("✓ Tabla 'sale_lines' OK");
            
        } catch (Exception e) {
            System.err.println("✗ Error al consultar líneas de venta: " + e.getMessage());
        }
    }
}
