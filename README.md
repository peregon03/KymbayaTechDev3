# Kymbaya Tech – Microservicios con Spring Boot

**Kymbaya Tech – Sistema web de gestión de tienda y pedidos basado en microservicios**

| | |
|---|---|
| Universidad | Universidad del Valle |
| Programa | Tecnología en Sistemas |
| Materia | Desarrollo de Software III |
| Docente | Mg(c). Juan Pablo Pinillos Reina |
| Integrantes | Michael Pérez González – 2266121 · Santiago Sánchez Cardona – 2359606 |
| Fecha de entrega | 17 de diciembre de 2026 |
| Repositorio | **[ENLACE DEL REPOSITORIO PENDIENTE]** ← reemplazar por la URL de GitHub |

Aplicación para pequeños comercios que hoy manejan clientes, inventario y pedidos en cuadernos u hojas de cálculo. Permite registrar clientes, administrar productos y su stock (con historial de movimientos) y crear pedidos que validan al cliente, toman los precios vigentes y descuentan el inventario automáticamente.

---

## Arquitectura

```
                    ┌────────────────────┐
  Navegador ──────▶ │  frontend-service  │  :8080  (Thymeleaf)
                    └─────────┬──────────┘
                              │ HTTP + JWT
                    ┌─────────▼──────────┐
                    │    api-gateway     │  :8090  (Spring Cloud Gateway, filtro JWT)
                    └──┬────────┬─────┬──┘
     /api/auth, /api/usuarios,  │     │ /api/pedidos
            /api/clientes       │     │
          ┌─────────────▼─┐ ┌───▼───────────────┐ ┌▼────────────────┐
          │usuarios-service│ │inventario-service │ │ pedidos-service │
          │     :8081      │ │      :8082        │ │     :8083       │
          └───────┬────────┘ └─────────┬─────────┘ └───┬─────────────┘
                  │                    │   ▲  REST     │ valida cliente y producto,
                  │                    │   └───────────┤ descuenta stock
                  └──────────┬─────────┴───────────────┘
                       ┌─────▼─────┐
                       │  MySQL 8  │ :3306 (3307 en el host) – base tienda_db
                       └───────────┘
```

![Arquitectura](docs/img/arquitectura.png)

- **Patrón API Gateway** (Spring Cloud Gateway): punto único de entrada, enrutamiento por ruta, validación del JWT y CORS.
- **DTO + Service + Repository** en todos los servicios: los controladores solo reciben y devuelven DTO (records con Bean Validation); la lógica está en servicios `@Transactional`; el acceso a datos en repositorios `JpaRepository`.
- **Comunicación síncrona REST** entre servicios con `RestClient`.
- **Sin Eureka** (opcional): el gateway y pedidos-service usan los nombres de los contenedores de Docker (`http://usuarios-service:8081`, etc.).
- **Una base de datos compartida** (`tienda_db`) para que las llaves foráneas exigidas existan en la BD; cada servicio solo accede por JPA a sus propias tablas y pide el resto por REST.

| Contenedor | Puerto | Rol | Tablas |
|---|---|---|---|
| `mysql` | 3307 → 3306 | Base de datos MySQL 8 | todas (`init.sql`) |
| `usuarios-service` | 8081 | Usuarios, autenticación JWT y clientes | `usuario`, `cliente` |
| `inventario-service` | 8082 | Productos y movimientos de inventario | `producto`, `movimiento_inventario` |
| `pedidos-service` | 8083 | **Servicio principal**: pedidos | `pedido`, `detalle_pedido` |
| `api-gateway` | 8090 | Patrón API Gateway | — |
| `frontend-service` | 8080 | Interfaz web Thymeleaf | — |

### Modelo de datos

![Modelo entidad-relación](docs/img/modelo_er.png)

| Exigencia | Tabla |
|---|---|
| Tabla A (principal) | `cliente` |
| Tabla B (principal) | `producto` |
| Tabla C (FK a A y B) | `pedido` (FK `cliente_id`) + `detalle_pedido` (FK `pedido_id`, FK `producto_id`) |
| Tabla D (FK a A o B) | `movimiento_inventario` (FK `producto_id`) |
| Extra | `usuario` (autenticación; `cliente.usuario_id` = vendedor asignado, FK opcional) |

Relaciones JPA: `Cliente @ManyToOne → Usuario`, `Usuario @OneToMany(mappedBy) → clientes`, `MovimientoInventario @ManyToOne → Producto`, `Producto @OneToMany(mappedBy) → movimientos`, `Pedido @OneToMany(mappedBy, cascade = ALL, orphanRemoval = true) → DetallePedido`, `DetallePedido @ManyToOne → Pedido`.

---

## Requisitos

- **Docker Desktop** (incluye Docker Compose v2). Nada más: la compilación se hace dentro de los contenedores.
- Opcional, para compilar fuera de Docker: Java 21+ (el wrapper `mvnw` descarga Maven).

## Cómo ejecutar

```bash
git clone [ENLACE DEL REPOSITORIO PENDIENTE]
cd tienda-microservicios
docker compose up --build        # o: docker-compose up --build
```

La primera vez tarda varios minutos (descarga imágenes y dependencias). Cuando `docker compose ps` muestre los 6 contenedores como *healthy*:

- Interfaz web: **http://localhost:8080**
- API Gateway: **http://localhost:8090**
- MySQL desde el host: `localhost:3307` (usuario `tienda` / `tienda123`, root / `root`)

Para cambiar contraseñas o el secreto JWT, copie `.env.example` como `.env` (el compose funciona sin `.env`, con valores por defecto).

Detener: `docker compose down` · Borrar también los datos: `docker compose down -v` (al volver a levantar se recarga `init.sql`).

### Compilar y probar sin Docker

```bash
./mvnw clean package          # Windows: mvnw.cmd clean package
```

## Credenciales de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN (incluye gestión de usuarios) |
| `vendedor` | `vendedor123` | VENDEDOR |

## Endpoints (a través del gateway, `http://localhost:8090`)

Todas las rutas salvo `/api/auth/**` requieren `Authorization: Bearer <token>`; `/api/usuarios/**` solo rol ADMIN.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | `{username, password}` → `{token, username, rol}` |
| POST | `/api/auth/register` | Registro público (crea usuarios VENDEDOR) |
| GET/POST | `/api/usuarios` | Listar / crear usuarios (ADMIN) |
| GET/PUT/DELETE | `/api/usuarios/{id}` | Consultar / actualizar / eliminar usuario (ADMIN) |
| GET/POST | `/api/clientes` | Listar / registrar clientes |
| GET | `/api/clientes/buscar?q=` | Buscar por nombre, documento o email |
| GET/PUT/DELETE | `/api/clientes/{id}` | Consultar / actualizar / eliminar cliente |
| GET/POST | `/api/productos?categoria=&nombre=` | Listar (filtros) / registrar productos |
| GET | `/api/productos/categorias` | Categorías existentes |
| GET/PUT/DELETE | `/api/productos/{id}` | Consultar / actualizar / eliminar producto |
| GET | `/api/productos/{id}/movimientos` | Historial de movimientos de un producto |
| GET/POST | `/api/inventario/movimientos` | Listar / registrar ENTRADA, SALIDA o AJUSTE (actualiza stock) |
| DELETE | `/api/inventario/movimientos/{id}` | Eliminar movimiento (revierte el stock) |
| POST | `/api/inventario/descontar` | `{productoId, cantidad, motivo}` – usado por pedidos-service (409 sin stock) |
| GET | `/api/pedidos?estado=&clienteId=` | Listar pedidos con filtros |
| GET | `/api/pedidos/{id}` | Detalle con nombre del cliente y de cada producto |
| POST | `/api/pedidos` | `{clienteId, observaciones, items:[{productoId, cantidad}]}` |
| PUT | `/api/pedidos/{id}` | Actualizar estado y observaciones |
| PATCH | `/api/pedidos/{id}/estado` | Cambiar solo el estado |
| DELETE | `/api/pedidos/{id}` | Eliminar (si estaba PENDIENTE devuelve el stock) |

Salud: `GET /actuator/health` en cada servicio.

Errores con formato uniforme: `{timestamp, status, error, message, path}` — 400 validación, 401 sin token/credenciales, 403 rol, 404 no encontrado, 409 conflicto (duplicados, stock insuficiente), 503 servicio no disponible.

**Colección Postman:** [`docs/postman/Tienda.postman_collection.json`](docs/postman/Tienda.postman_collection.json) (el request *Login* guarda el token en la variable `token`).

### Flujo de creación de un pedido

1. pedidos-service valida el cliente en usuarios-service (`GET /api/clientes/{id}`).
2. Consulta precio, estado y stock de cada producto en inventario-service; si falta stock responde 409 sin guardar nada.
3. Calcula subtotales y total, y guarda el pedido con sus detalles (estado PENDIENTE).
4. Descuenta el stock de cada producto (`POST /api/inventario/descontar`, que registra una SALIDA con motivo `Pedido #id`). Si un descuento falla, se **compensa**: se devuelve lo descontado y se elimina el pedido.

Cancelar un pedido o eliminarlo estando PENDIENTE devuelve el stock con movimientos de ENTRADA.

---

## Estructura del repositorio

```
tienda-microservicios/
├── docker-compose.yml        # 6 contenedores, red tienda-net, healthchecks
├── .env.example
├── pom.xml                   # POM padre (multi-módulo) + mvnw
├── database/init.sql         # esquema + datos iniciales
├── usuarios-service/         # Dockerfile, pom.xml, src/
├── inventario-service/
├── pedidos-service/
├── api-gateway/
├── frontend-service/
├── scripts/                  # capturas automáticas y generación del PDF
└── docs/
    ├── Proyecto_Final_Tienda_Microservicios.pdf
    ├── Proyecto_Final_Tienda_Microservicios.md   # fuente editable
    ├── img/                  # arquitectura.png, modelo_er.png
    ├── capturas/
    └── postman/
```

Cada servicio sigue la misma estructura de paquetes: `controller`, `dto`, `entity`, `mapper`, `repository`, `service`, `client` (si aplica), `exception`, `config`.

## Pruebas

Pruebas unitarias con JUnit 5 + Mockito (`./mvnw test`):

- `CalculadoraPedidoTest` y `PedidoServiceImplTest`: cálculo de subtotales y total, agrupación de líneas, rechazo sin stock y compensación.
- `InventarioServiceImplTest`: descuento de stock y error 409 por stock insuficiente.
- `ClienteServiceImplTest`, `AuthServiceImplTest`: documento duplicado, login con BCrypt.
- `JwtAuthenticationFilterTest`: 401 sin token o token inválido, 403 por rol, rutas públicas.

## Capturas

Con el sistema levantado: `node scripts/capturas.js` (ver [`scripts/README.md`](scripts/README.md)). Las imágenes quedan en `docs/capturas/`.

## Publicar en GitHub

El repositorio local ya tiene el historial de commits en la rama `main`. Para publicarlo:

```bash
git remote add origin https://github.com/<usuario>/tienda-microservicios.git
git push -u origin main
```

Después reemplace **`[ENLACE DEL REPOSITORIO PENDIENTE]`** en este README y en `docs/Proyecto_Final_Tienda_Microservicios.md`, y regenere el PDF (`node scripts/generar-pdf.js`).
