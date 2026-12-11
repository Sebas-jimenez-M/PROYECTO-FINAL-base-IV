# Descripción Técnica del Proyecto: NexusGames Store

**Proyecto:** NexusGames Store — Sistema Full-Stack de Gestión y Venta de Videojuegos  
**Asignatura:** Bases de Datos IV  
**Institución:** Instituto Tecnológico Sanmiguelense de Estudios Superiores (ITSES)  
**Repositorio Oficial:** https://github.com/Sebas-jimenez-M/PROYECTO-FINAL-base-IV.git

---

## 1. Descripción del Proyecto y Problemática que Resuelve

**NexusGames Store** es una plataforma web Full-Stack diseñada para administrar el inventario de videojuegos, el padrón de clientes gamers, el ciclo de vida de órdenes de compra y el análisis estadístico comercial mediante MongoDB como motor NoSQL documental.

### Problemática abordada

En los sistemas comerciales de venta de videojuegos, suelen presentarse tres retos críticos:

1. **Integridad histórica en órdenes de compra:** Si el precio o el título de un videojuego cambia en el catálogo después de realizada una venta, las consultas históricas no deben alterarse retroactivamente. El uso de **documentos embebidos (`items`)** dentro de la colección `pedidos` resuelve este problema almacenando una instantánea de cada ítem adquirido (`titulo`, `plataforma`, `precioUnitario`, `cantidad`, `subtotal`).
2. **Consistencia de inventario ante ventas, cancelaciones y eliminaciones:** Las tiendas requieren validar existencias antes de confirmar una orden, descontar automáticamente las unidades vendidas y reintegrar el stock cuando un pedido es cancelado o eliminado.
3. **Consultas dinámicas y analítica sin sobrecarga de uniones:** El catálogo exige búsquedas flexibles (insensibles a mayúsculas, rangos de precio, alertas de stock crítico y disponibilidad por género) junto con agregaciones analíticas en tiempo real sobre inventario y ventas por plataforma.

---

## 2. Arquitectura General y Stack Tecnológico

| Capa | Tecnología / Implementación |
| :--- | :--- |
| **Lenguaje y Runtime** | Java JDK 25+ (sin Lombok; POJOs estándar con constructores, getters/setters y `record` para DTOs analíticos) |
| **Backend** | Spring Boot 4.0.10, Spring Web MVC, Spring Data MongoDB, Spring Boot Validation |
| **Frontend** | Thymeleaf (`th:fragment` / `th:replace`), Bootstrap 5.3 + Bootstrap Icons (CDN), tema oscuro/gamer responsivo |
| **Base de Datos** | MongoDB en Docker (contenedor `mongodb`, base de datos `nexusgames_db`) |
| **Control de Versiones** | Git en rama `main` sincronizado con GitHub |

### Organización de Paquetes (`com.itses.nexusgames`)

- `model`: `Videojuego`, `Cliente`, `ItemPedido` (embebido sin `@Document`), `Pedido`.
- `dto`: `ReporteGeneroDTO`, `ReporteVentasPlataformaDTO`, `PedidoFormDTO` (con `ItemFormDTO` anidado).
- `repository`: `VideojuegoRepository`, `ClienteRepository`, `PedidoRepository`.
- `service`: `VideojuegoService`, `ClienteService`, `PedidoService`, `ReporteService`.
- `controller`: `HomeController`, `VideojuegoController`, `ClienteController`, `PedidoController`, `ReporteController`.

---

## 3. Modelado NoSQL: Colecciones, Documentos Embebidos e Índices

El script `database/init-mongo.js` limpia colecciones previas, crea las 3 colecciones en `nexusgames_db`, define los índices y carga 20 registros iniciales por colección:

### Colección `videojuegos` (20 documentos)
- **Campos:** `_id`, `codigoSku`, `titulo`, `genero`, `plataforma`, `desarrollador`, `anioLanzamiento`, `precio`, `stock`, `clasificacionEsrb`, `imagenUrl`.
- **Índices:**
  - `idx_videojuegos_codigo_sku_unique`: `{ codigoSku: 1 }` con `{ unique: true }`.
  - `idx_videojuegos_genero_plataforma_precio`: compuesto `{ genero: 1, plataforma: 1, precio: 1 }`.
  - `idx_videojuegos_texto_titulo_desarrollador`: de texto `{ titulo: "text", desarrollador: "text" }`.

### Colección `clientes` (20 documentos)
- **Campos:** `_id`, `nombreCompleto`, `email`, `telefono`, `gamerTag`, `ciudad`, `fechaRegistro`.
- **Índices:**
  - `idx_clientes_email_unique`: `{ email: 1 }` con `{ unique: true }`.

### Colección `pedidos` (20 documentos con 1 a 3 ítems embebidos)
- **Campos:** `_id`, `clienteId`, `clienteNombre`, `clienteEmail`, `fechaPedido`, `estado`, `metodoPago`, `total`, `items`.
- **Subdocumento embebido `items[]` (`ItemPedido`):** `videojuegoId`, `titulo`, `plataforma`, `cantidad`, `precioUnitario`, `subtotal`.
- **Índices:**
  - `idx_pedidos_fecha_estado`: compuesto `{ fechaPedido: -1, estado: 1 }`.

---

## 4. Funciones y Alcances Implementados

### 4.1 Operaciones CRUD y Reglas de Negocio
- **Videojuegos (`/videojuegos`):** Alta, edición, listado y eliminación con validación de campos (`@NotBlank`, `@DecimalMin`, `@Min`, `@Max`) y control de unicidad sobre `codigoSku`.
- **Clientes (`/clientes`):** Alta, edición, listado y eliminación con validación de `@Email` y unicidad de correo electrónico.
- **Pedidos (`/pedidos`):**
  - Formulario dinámico multi-ítem (`PedidoFormDTO`) que permite seleccionar al cliente y agregar o quitar videojuegos antes de confirmar.
  - Validación de existencias acumuladas por título, descuento de inventario en `VideojuegoService`/`PedidoRepository` y cálculo automático de `subtotal` y `total` en el servidor.
  - Vista detallada (`/pedidos/{id}`) con tabla de subdocumentos `items` embebidos y cambio de estado (`PENDIENTE`, `PROCESANDO`, `ENVIADO`, `ENTREGADO`, `CANCELADO`), restaurando o volviendo a descontar el stock automáticamente al cancelar o reactivar un pedido, así como al eliminarlo.

### 4.2 Consultas `@Query` en JSON Nativo
- **`VideojuegoRepository`:**
  1. `buscarPorTituloODesarrollador`: `{ '$or': [ { 'titulo': { '$regex': ?0, '$options': 'i' } }, { 'desarrollador': { '$regex': ?0, '$options': 'i' } } ] }`
  2. `buscarPorPlataformaYRangoPrecio`: `{ 'plataforma': ?0, 'precio': { '$gte': ?1, '$lte': ?2 } }`
  3. `buscarConStockBajo`: `{ 'stock': { '$lte': ?0 } }`
  4. `buscarDisponiblesPorGenero`: `{ 'genero': ?0, 'stock': { '$gt': 0 } }`
- **`ClienteRepository`:**
  - Búsqueda por `gamerTag` o `nombreCompleto` con `$or` / `$regex` y filtrado por `email`.
- **`PedidoRepository`:**
  - Filtrado por `estado`, por `clienteEmail` y combinación de ambos.

### 4.3 Aggregation Pipeline (`ReporteService` con `MongoTemplate`)
1. **`obtenerEstadisticasPorGenero()`:** Agrupa la colección `videojuegos` por `genero`, calculando el conteo de títulos (`totalTitulos`), suma de inventario (`stockTotal`) y precio promedio (`precioPromedio`), ordenados descendentemente por cantidad de títulos.
2. **`obtenerVentasPorPlataforma()`:** Filtra pedidos distintos de `CANCELADO`, aplica `$unwind` sobre `items` y agrupa por `items.plataforma` para calcular unidades vendidas (`unidadesVendidas`) e ingresos totales (`ingresosTotales`), ordenados descendentemente por ingresos.

### 4.4 Interfaz Web Thymeleaf + Bootstrap 5
- Fragmentos reutilizables en `src/main/resources/templates/fragments/layout.html` (`head`, `navbar`, `alerts`, `footer`) integrados mediante `th:replace`.
- Tablero inicial (`/`), buscador dinámico de catálogo conectado a las 4 consultas `@Query`, CRUD completo de las 3 entidades y módulo `/reportes` con indicadores KPI, tablas y barras de progreso Bootstrap 5.

---

## 5. Instrucciones de Despliegue y Ejecución

### Paso 1: Verificar contenedor Docker de MongoDB
```powershell
docker ps --filter "name=mongodb"
```

### Paso 2: Cargar el script inicial en MongoDB
```powershell
# PowerShell:
Get-Content -Raw -Encoding UTF8 "database/init-mongo.js" | docker exec -i mongodb mongosh -u "nraboy" -p "password1234" --authenticationDatabase "admin"
```

### Paso 3: Empaquetar y ejecutar el proyecto Spring Boot
```powershell
# Compilar y generar JAR limpio
.\mvnw.cmd clean package -DskipTests

# Ejecutar aplicación empaquetada
java -jar target\nexusgames-0.0.1-SNAPSHOT.jar
```

La aplicación queda disponible en `http://localhost:8080`, conectada a `mongodb://nraboy:password1234@localhost:27017/nexusgames_db?authSource=admin`.
