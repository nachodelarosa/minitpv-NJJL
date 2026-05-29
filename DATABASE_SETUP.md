# Guía de Configuración de Base de Datos MySQL para minitpv

## Paso 1: Instalar MySQL

### En Linux (Ubuntu/Debian):
```bash
sudo apt-get update
sudo apt-get install mysql-server
sudo mysql_secure_installation
```

### En Windows:
Descargar e instalar desde: https://dev.mysql.com/downloads/mysql/

### En macOS:
```bash
brew install mysql
mysql_secure_installation
```

## Paso 2: Crear la Base de Datos

Accede al cliente MySQL:
```bash
mysql -u root -p
```

Luego ejecuta los siguientes comandos SQL:

```sql
-- Crear la base de datos
CREATE DATABASE minitpv_db;

-- Crear usuario (opcional pero recomendado)
CREATE USER 'minitpv_user'@'localhost' IDENTIFIED BY 'minitpv_password';
GRANT ALL PRIVILEGES ON minitpv_db.* TO 'minitpv_user'@'localhost';
FLUSH PRIVILEGES;

-- Usar la base de datos
USE minitpv_db;
```

## Paso 3: Cargar el Schema y Datos

Ejecuta los scripts SQL desde la carpeta `src/main/resources/db/`:

```bash
# Desde el cliente MySQL
mysql -u root -p minitpv_db < src/main/resources/db/schema.sql
mysql -u root -p minitpv_db < src/main/resources/db/data.sql

# O si usas el usuario creado:
mysql -u minitpv_user -p minitpv_db < src/main/resources/db/schema.sql
mysql -u minitpv_user -p minitpv_db < src/main/resources/db/data.sql
```

## Paso 4: Configurar la Conexión en Java

Edita el archivo `src/main/resources/database.properties` con tus credenciales:

```properties
db.host=localhost
db.port=3306
db.name=minitpv_db
db.user=root
db.password=tu_contraseña
db.driver=com.mysql.cj.jdbc.Driver
db.timezone=UTC
```

**O si usast el usuario creado:**
```properties
db.user=minitpv_user
db.password=minitpv_password
```

## Paso 5: Verificar la Conexión

En la clase `AppTest.java` o crea una clase de prueba:

```java
import org.iesvdm.config.DatabaseConnection;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            Connection conn = dbConnection.getConnection();
            
            if (dbConnection.isConnected()) {
                System.out.println("✓ Conexión a la BD exitosa");
            }
            
            dbConnection.closeConnection();
        } catch (Exception e) {
            System.err.println("✗ Error de conexión: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

## Paso 6: Verificar la Base de Datos

Desde MySQL, verifica que los datos se cargaron correctamente:

```sql
USE minitpv_db;
SELECT * FROM products;
SELECT COUNT(*) as total_productos FROM products;
```

Deberías ver 4 productos:
- PROD001 - Ratón inalámbrico
- PROD002 - Teclado USB
- PROD003 - Memoria USB 32GB
- PROD004 - Cable HDMI

## Solución de problemas

### Error: "Access denied for user"
- Verifica que el usuario y contraseña son correctos en `database.properties`
- Asegúrate de que el usuario tiene permisos en la base de datos

### Error: "Unknown database"
- Verifica que la base de datos se creó correctamente: `SHOW DATABASES;`
- Crea la base de datos si no existe

### Error: "Communications link failure"
- Verifica que MySQL está corriendo: `sudo service mysql status` (Linux)
- Comprueba que está en localhost:3306
- En `database.properties` la propiedad `useSSL=false` puede necesitar ajustarse según tu configuración

### Error: "No suitable driver found"
- Verifica que la dependencia MySQL está en el `pom.xml`
- Ejecuta `mvn clean compile` para descargarla

## Estructura de tablas

### Tabla: products
| Campo | Tipo | Restricciones |
|-------|------|---------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| code | VARCHAR(30) | NOT NULL, UNIQUE |
| name | VARCHAR(120) | NOT NULL |
| description | TEXT | |
| price | DECIMAL(10,2) | NOT NULL, >= 0 |
| stock | INT | NOT NULL, >= 0 |
| active | BOOLEAN | DEFAULT TRUE |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

### Tabla: sales
| Campo | Tipo | Restricciones |
|-------|------|---------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| sale_date | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| subtotal | DECIMAL(10,2) | NOT NULL, >= 0 |
| tax | DECIMAL(10,2) | NOT NULL, >= 0 |
| total | DECIMAL(10,2) | NOT NULL, >= 0 |

### Tabla: sale_lines
| Campo | Tipo | Restricciones |
|-------|------|---------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| sale_id | BIGINT | FOREIGN KEY → sales(id) |
| product_id | BIGINT | FOREIGN KEY → products(id) |
| quantity | INT | NOT NULL, > 0 |
| unit_price | DECIMAL(10,2) | NOT NULL, >= 0 |
| line_total | DECIMAL(10,2) | NOT NULL, >= 0 |

## Notas importantes

- La clase `DatabaseConnection` implementa el patrón Singleton para garantizar una única conexión
- La conexión se mantiene abierta durante toda la sesión de la aplicación
- Usa `getInstance().getConnection()` para obtener la conexión en cualquier parte del código
- Llama a `getInstance().closeConnection()` al finalizar la aplicación
