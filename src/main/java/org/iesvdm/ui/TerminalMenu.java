package org.iesvdm.ui;

import org.iesvdm.model.Product;
import org.iesvdm.model.SaleLine;
import org.iesvdm.service.ProductService;
import org.iesvdm.service.SaleService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TerminalMenu {

    private static final ProductService productService = new ProductService();
    private static final SaleService saleService = new SaleService();

    public static void main(String[] args) {
        showMenu();
    }

    public static void showMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("====================================");
            System.out.println("        MINITPV JAVA STORE");
            System.out.println("====================================");
            System.out.println("1. Registrar producto");
            System.out.println("2. Listar productos");
            System.out.println("3. Buscar producto por código");
            System.out.println("4. Realizar venta");
            System.out.println("5. Ver historial de ventas");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");

            String option = scanner.nextLine().trim();
            System.out.println();

            switch (option) {
                case "1":
                    registerProduct(scanner);
                    break;
                case "2":
                    listProducts();
                    break;
                case "3":
                    searchProduct(scanner);
                    break;
                case "4":
                    makeSale(scanner);
                    break;
                case "5":
                    historySales();
                    break;
                case "6":
                    System.out.println("Saliendo...");
                    running = false;
                    break;
                default:
                    System.out.println("Opción no válida. Intenta de nuevo.");
            }

            if (running) {
                System.out.println();
                System.out.print("Presiona Enter para continuar...");
                scanner.nextLine();
                System.out.println();
            }
        }

        scanner.close();
    }

    private static void registerProduct(Scanner scanner) {
        try {
            System.out.print("Código: ");
            String code = scanner.nextLine().trim();
            System.out.print("Nombre: ");
            String name = scanner.nextLine().trim();
            System.out.print("Descripción: ");
            String description = scanner.nextLine().trim();
            System.out.print("Precio: ");
            BigDecimal price = new BigDecimal(scanner.nextLine().trim());
            System.out.print("Stock: ");
            int stock = Integer.parseInt(scanner.nextLine().trim());

            Product product = new Product();
            product.setCode(code);
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setStock(stock);

            boolean created = productService.registerProduct(product);
            if (created) {
                System.out.println("Producto registrado correctamente.");
            } else {
                System.out.println("Ya existe un producto con ese código.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            System.err.println("Error al registrar producto: " + e.getMessage());
        }
    }

    private static void listProducts() {
        try {
            List<Product> products = productService.listActiveProducts();
            if (products.isEmpty()) {
                System.out.println("No hay productos activos registrados.");
                return;
            }
            System.out.println("ID | CÓDIGO | NOMBRE | PRECIO | STOCK");
            System.out.println("--------------------------------------------------");
            for (Product product : products) {
                System.out.printf("%d | %s | %s | %.2f | %d\n",
                        product.getId(),
                        product.getCode(),
                        product.getName(),
                        product.getPrice(),
                        product.getStock());
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
    }

    private static void searchProduct(Scanner scanner) {
        try {
            System.out.print("Código del producto: ");
            String code = scanner.nextLine().trim();
            Product product = productService.findByCode(code);
            if (product == null) {
                System.out.println("No se encontró ningún producto con ese código.");
                return;
            }
            System.out.println("Producto encontrado:");
            System.out.println("ID: " + product.getId());
            System.out.println("Código: " + product.getCode());
            System.out.println("Nombre: " + product.getName());
            System.out.println("Descripción: " + product.getDescription());
            System.out.println("Precio: " + product.getPrice());
            System.out.println("Stock: " + product.getStock());
            System.out.println("Activo: " + product.isActive());
            System.out.println("Creado: " + product.getCreatedAt());
        } catch (SQLException e) {
            System.err.println("Error al buscar producto: " + e.getMessage());
        }
    }

    private static void makeSale(Scanner scanner) {
        List<SaleLine> lines = new ArrayList<>();
        List<String> productNames = new ArrayList<>();
        boolean adding = true;
        BigDecimal subtotal = BigDecimal.ZERO;

        while (adding) {
            System.out.print("Código del producto: ");
            String code = scanner.nextLine().trim();
            try {
                Product product = productService.findByCode(code);
                if (product == null) {
                    System.out.println("Producto no encontrado. Intenta otro código.");
                    continue;
                }
                if (!product.isActive()) {
                    System.out.println("El producto no está activo.");
                    continue;
                }
                System.out.println("Producto: " + product.getName());
                System.out.println("Precio unitario: " + product.getPrice() + " €");
                System.out.println("Stock disponible: " + product.getStock());
                System.out.print("Cantidad: ");
                int quantity = Integer.parseInt(scanner.nextLine().trim());
                if (quantity <= 0) {
                    System.out.println("La cantidad debe ser mayor que cero.");
                    continue;
                }
                if (quantity > product.getStock()) {
                    System.out.println("Stock insuficiente. Stock actual: " + product.getStock());
                    continue;
                }

                SaleLine line = new SaleLine();
                line.setProductId(product.getId());
                line.setQuantity(quantity);
                line.setUnitPrice(product.getPrice());
                line.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
                lines.add(line);
                productNames.add(product.getName());
                subtotal = subtotal.add(line.getLineTotal());

                System.out.println();
                System.out.println("Producto añadido al carrito.");
                System.out.println();
                System.out.print("¿Desea añadir otro producto? S/N: ");
                String answer = scanner.nextLine().trim();
                adding = answer.equalsIgnoreCase("s");
            } catch (SQLException e) {
                System.err.println("Error al buscar producto: " + e.getMessage());
                return;
            }
        }

        if (lines.isEmpty()) {
            System.out.println("No se agregó ningún producto a la venta.");
            return;
        }

        try {
            long saleId = saleService.createSale(lines);
            if (saleId > 0) {
                BigDecimal tax = subtotal.multiply(new BigDecimal("0.21")).setScale(2, BigDecimal.ROUND_HALF_UP);
                BigDecimal total = subtotal.add(tax);
                printReceipt(saleId, productNames, lines, subtotal, tax, total);
            } else {
                System.out.println("No se pudo registrar la venta.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Error al realizar la venta: " + e.getMessage());
        }
    }

    private static void printReceipt(long saleId, List<String> productNames, List<SaleLine> lines, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        System.out.println("====================================");
        System.out.println("           TICKET DE COMPRA");
        System.out.println("====================================");
        System.out.println("Venta Nº: " + saleId);
        System.out.println("Fecha: " + LocalDateTime.now().withNano(0));
        System.out.println();
        System.out.printf("%-22s %5s %10s%n", "Producto", "Cant.", "Total");
        System.out.println("------------------------------------");
        for (int i = 0; i < lines.size(); i++) {
            SaleLine line = lines.get(i);
            String name = productNames.get(i);
            System.out.printf("%-22s %5d %9.2f €%n", name, line.getQuantity(), line.getLineTotal());
        }
        System.out.println("------------------------------------");
        System.out.printf("%-28s %9.2f €%n", "Subtotal:", subtotal);
        System.out.printf("%-28s %9.2f €%n", "IVA 21%:", tax);
        System.out.printf("%-28s %9.2f €%n", "TOTAL:", total);
        System.out.println();
        System.out.println("Gracias por su compra.");
        System.out.println("====================================");
    }

    private static void historySales() {
        try {
            List<org.iesvdm.model.Sale> sales = saleService.getAllSales();
            if (sales.isEmpty()) {
                System.out.println("No hay ventas registradas.");
                return;
            }
            for (org.iesvdm.model.Sale sale : sales) {
                System.out.println("====================================");
                System.out.println("Venta ID: " + sale.getId());
                System.out.println("Fecha: " + sale.getSaleDate());
                System.out.println("Subtotal: " + sale.getSubtotal());
                System.out.println("IVA: " + sale.getTax());
                System.out.println("Total: " + sale.getTotal());
                List<SaleLine> lines = saleService.getSaleLines(sale.getId());
                if (lines.isEmpty()) {
                    System.out.println("Sin líneas de venta.");
                } else {
                    System.out.println("Líneas:");
                    System.out.println("ProductoId | Cantidad | Precio unitario | Total línea");
                    for (SaleLine line : lines) {
                        System.out.printf("%d | %d | %.2f | %.2f\n",
                                line.getProductId(),
                                line.getQuantity(),
                                line.getUnitPrice(),
                                line.getLineTotal());
                    }
                }
            }
            System.out.println("====================================");
        } catch (SQLException e) {
            System.err.println("Error al obtener el historial de ventas: " + e.getMessage());
        }
    }
}
