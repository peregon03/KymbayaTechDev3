# Capturas del sistema funcionando — instrucciones para Claude Code

Copia todas las imágenes PNG de esta carpeta a `docs/capturas/` **con estos mismos nombres**. Después insértalas en el PDF (Anexo "Capturas del sistema funcionando") **en este orden**, cada una con su pie de figura. Si el documento ya espera otros nombres (por ejemplo `01_docker_compose_ps.png`), actualiza las referencias del documento a estos nombres; no cambies el nombre de las imágenes.

| # | Archivo | Pie de figura sugerido | Sección del documento |
|---|---|---|---|
| 1 | `01_docker_compose_up_logs.png` | Ejecución de `docker-compose up`: api-gateway en estado *Healthy* y frontend-service iniciado (Spring Boot 3.4.5, Java 21). El log de usuarios-service muestra el inicio de sesión de admin. | Docker |
| 2 | `02_login.png` | Pantalla de inicio de sesión de Kymbaya Tech. | Front-end |
| 3 | `03_dashboard.png` | Panel principal: totales de clientes, productos y pedidos, alertas de stock bajo y últimos pedidos. | Front-end |
| 4 | `04_menu_navegacion.png` | Menú de navegación desplegado: Inicio, Clientes, Productos, Inventario, Pedidos y Usuarios (rol ADMIN). | Front-end (menú) |
| 5 | `05_clientes_listado.png` | Listado de clientes con búsqueda y acciones (CRUD). | Front-end (listado) |
| 6 | `06_clientes_formulario.png` | **PENDIENTE**: formulario de registro de cliente. | Front-end (formulario) |
| 7 | `07_productos_listado.png` | Listado de productos con filtro por categoría y resaltado de stock bajo. | Front-end (listado) |
| 8 | `08_productos_formulario.png` | **PENDIENTE**: formulario de registro de producto. | Front-end (formulario) |
| 9 | `09_inventario_movimientos.png` | **PENDIENTE**: listado y registro de movimientos de inventario (tabla D). | Front-end / BD |
| 10 | `10_pedidos_listado.png` | Listado de pedidos con filtro por estado. | Front-end (listado) |
| 11 | `11_pedido_nuevo_formulario.png` | **PENDIENTE**: formulario de nuevo pedido con varias líneas de producto. | Front-end (formulario) |
| 12 | `12_pedido_detalle.png` | Detalle del pedido #6: líneas, subtotales, total y actualización de estado. | Front-end / API |
| 13 | `13_gateway_health.png` | Endpoint `/actuator/health` del API Gateway (puerto 8090) con estado UP. | Arquitectura (Gateway) |
| 14 | `14_api_login_token.png` | Postman: `POST /api/auth/login` por el gateway devuelve el token JWT (200). | API REST / Seguridad |
| 15 | `15_api_sin_token_401.png` | Postman: `GET /api/productos` sin token → 401 Unauthorized desde el filtro JWT del gateway. | Patrón API Gateway |
| 16 | `16_api_con_token_200.png` | Postman: `GET /api/productos` con Bearer Token → 200 con el listado en JSON. | API REST |
| 17 | `17_mysql_tablas.png` | Consultas `SELECT` en MySQL (contenedor tienda-mysql): tablas usuario y cliente con los datos iniciales y la FK `usuario_id`. | Base de datos |

## Notas para Code
- Las capturas marcadas **PENDIENTE** todavía no existen. Deja en el PDF el marcador `[CAPTURA PENDIENTE: <nombre de archivo>]` en su lugar y avísame al terminar. No inventes imágenes.
- En `17_mysql_tablas.png` las tildes se ven mal (`G?mez`). Es un problema de codificación de la consola de Windows, no de la base de datos: en la interfaz web (`05_clientes_listado.png`) se ven bien. Si quieres, agrega una nota breve en el pie de figura.
- Las imágenes miden entre 940 y 1550 px de ancho. Insértalas al ancho de la página (las de `04` y `13` son bajas; no las estires en altura).
- No hace falta editar las imágenes.
