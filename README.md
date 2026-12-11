# NexusGames Store — Sistema Full-Stack de Gestión y Venta de Videojuegos

**Materia:** Bases de Datos IV  
**Institución:** Instituto Tecnológico Sanmiguelense de Estudios Superiores (ITSES)  
**Repositorio Oficial:** https://github.com/Sebas-jimenez-M/PROYECTO-FINAL-base-IV.git

---

## Descripción del Proyecto y Problemática que Resuelve

**NexusGames Store** es una aplicación web Full-Stack orientada a la administración integral de una tienda de videojuegos: catálogo de títulos, registro de clientes gamers, procesamiento de órdenes de compra con ítems embebidos y generación de reportes analíticos en tiempo real.

En tiendas especializadas con inventarios dinámicos y múltiples plataformas, los esquemas relacionales rígidos suelen requerir múltiples uniones para consultar el detalle histórico de cada orden de compra. Mediante **MongoDB** y **Spring Data MongoDB**, este proyecto resuelve:

1. **Trazabilidad histórica de pedidos:** los subdocumentos embebidos en `pedidos.items` conservan título, plataforma, cantidad, precio unitario y subtotal al momento de la compra.
2. **Control estricto de inventario:** validación previa de disponibilidad al confirmar pedidos, descuento automático de stock y restauración al cancelar o eliminar órdenes.
3. **Consultas optimizadas y analítica:** uso de índices únicos, compuestos y de texto, consultas nativas `@Query` en JSON y **Aggregation Pipelines** para obtener métricas por género y ventas reales por plataforma.

---

## Stack Tecnológico

- **Lenguaje y Runtime:** Java JDK 25+ (sin Lombok; clases Java estándar con constructores, getters y setters, y `record` para DTOs de reporte).
- **Backend:** Spring Boot 4.0.10, Spring Data MongoDB, Spring Boot Validation, Spring Web MVC.
- **Frontend:** Thymeleaf (`th:fragment` / `th:replace`) + Bootstrap 5.3 + Bootstrap Icons vía CDN.
- **Base de Datos:** MongoDB ejecutándose en contenedor Docker (`mongodb`, base `nexusgames_db`).
- **Construcción:** Maven / Maven Wrapper (`mvnw.cmd` / `mvnw`).

---

## Arquitectura y Alcances

### 1. Modelado NoSQL (`database/init-mongo.js` y `com.itses.nexusgames.model`)

- **`videojuegos` (`Videojuego`):** catálogo con `codigoSku`, `titulo`, `genero`, `plataforma`, `desarrollador`, `anioLanzamiento`, `precio`, `stock`, `clasificacionEsrb` e `imagenUrl`.
  - Índices: único en `codigoSku`, compuesto `{ genero: 1, plataforma: 1, precio: 1 }` e índice de texto en `titulo` y `desarrollador`.
- **`clientes` (`Cliente`):** registro de compradores con `nombreCompleto`, `email`, `telefono`, `gamerTag`, `ciudad` y `fechaRegistro`.
  - Índice: único en `email`.
- **`pedidos` (`Pedido` + `ItemPedido` embebido):** órdenes con referencia a `clienteId`, datos del cliente, `fechaPedido`, `estado`, `metodoPago`, `total` y arreglo embebido `items`.
  - Índice: compuesto `{ fechaPedido: -1, estado: 1 }`.

### 2. Capas MVC (`com.itses.nexusgames`)

- **`model`:** `Videojuego`, `Cliente`, `ItemPedido` (embebido sin `@Document`), `Pedido`.
- **`dto`:** `ReporteGeneroDTO`, `ReporteVentasPlataformaDTO`, `PedidoFormDTO`.
- **`repository`:**
  - `VideojuegoRepository`: 4 consultas `@Query` en JSON nativo (`$or`/`$regex` insensible por título/desarrollador, plataforma + rango `$gte`/`$lte`, alerta de stock `<=` y género disponible con `stock > 0`).
  - `ClienteRepository`: consultas `@Query` por `gamerTag`/`nombreCompleto` y por `email`.
  - `PedidoRepository`: consultas `@Query` por `estado`, `clienteEmail` y filtro combinado.
- **`service`:** `VideojuegoService`, `ClienteService`, `PedidoService` (control de stock y cálculo de subtotales/totales) y `ReporteService` (`MongoTemplate` + `Aggregation.newAggregation(...)`).
- **`controller`:** `HomeController`, `VideojuegoController`, `ClienteController`, `PedidoController` y `ReporteController`.

### 3. Vistas Thymeleaf (`src/main/resources/templates`)

- **`fragments/layout.html`:** fragmentos comunes `head(titulo)`, `navbar(seccion)`, `alerts` y `footer`.
- **Módulos:** tablero inicial (`/`), CRUD y filtros `@Query` de videojuegos (`/videojuegos`), CRUD y búsqueda de clientes (`/clientes`), gestión de pedidos multi-ítem y detalle (`/pedidos`), y vista analítica con barras de progreso Bootstrap 5 (`/reportes`).

---

## Despliegue de MongoDB en Docker y Ejecución

### 1. Inicializar la base de datos `nexusgames_db`

Con el contenedor Docker `mongodb` activo:

```powershell
# En Windows PowerShell:
Get-Content -Raw -Encoding UTF8 "database/init-mongo.js" | docker exec -i mongodb mongosh -u "nraboy" -p "password1234" --authenticationDatabase "admin"
```

```bash
# En Bash / Linux / macOS:
docker exec -i mongodb mongosh -u "nraboy" -p "password1234" --authenticationDatabase "admin" < database/init-mongo.js
```

### 2. Configuración de conexión (`src/main/resources/application.properties`)

```properties
spring.application.name=NexusGames
server.port=8080

spring.mongodb.uri=mongodb://nraboy:password1234@localhost:27017/nexusgames_db?authSource=admin
spring.data.mongodb.auto-index-creation=true
```

### 3. Compilar, empaquetar y ejecutar la aplicación

```powershell
# Empaquetado limpio (.jar ejecutable en target/)
.\mvnw.cmd clean package -DskipTests

# Ejecutar desde el .jar generado
java -jar target\nexusgames-0.0.1-SNAPSHOT.jar

# O ejecutar directamente en desarrollo
.\mvnw.cmd spring-boot:run
```

Una vez iniciada la aplicación, abre en el navegador: **http://localhost:8080**

---

## Documentación Detallada

Consulta el documento técnico completo en [docs/DESCRIPCION_PROYECTO.md](docs/DESCRIPCION_PROYECTO.md).
