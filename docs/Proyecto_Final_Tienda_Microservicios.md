---
universidad: Universidad del Valle
programa: Tecnología en Sistemas
materia: Desarrollo de Software III
titulo: "Kymbaya Tech: Sistema web de gestión de tienda y pedidos basado en microservicios"
integrantes: Michael Pérez González – 2266121 | Santiago Sánchez Cardona – 2359606
docente: Mg(c). Juan Pablo Pinillos Reina
lugar_fecha: Santiago de Cali, 17 de diciembre de 2026
---

## 1. Descripción del problema

### 1.1 Contexto

En Colombia una gran parte del comercio minorista está formada por tiendas de barrio, minimercados, papelerías y pequeños distribuidores. En la mayoría de estos negocios la información de clientes, inventario y pedidos se lleva en cuadernos, en hojas de cálculo sueltas o, simplemente, en la memoria del dueño. Esta forma de trabajar funciona mientras el negocio es muy pequeño, pero empieza a fallar cuando crecen el número de productos, de clientes que piden a domicilio o fían, y de personas que atienden el mostrador.

Los problemas más comunes que identificamos son:

- **Inventario desactualizado:** las ventas no descuentan automáticamente las existencias, por lo que el tendero descubre que un producto se agotó cuando un cliente lo pide.
- **Pedidos difíciles de rastrear:** no hay un registro claro de qué pidió cada cliente, cuánto se le cobró, si ya pagó o si el pedido ya fue enviado.
- **Errores en los totales:** los precios cambian con frecuencia y los cálculos se hacen a mano o en hojas de cálculo con fórmulas que se dañan fácilmente.
- **Sin trazabilidad:** no queda historial de entradas de mercancía, salidas, productos averiados o vencidos, por lo que es difícil explicar diferencias en el stock.
- **Información en un solo lugar físico:** el cuaderno o el archivo están en un solo equipo y solo una persona puede usarlos a la vez.

### 1.2 Usuario final

El sistema está pensado para dos tipos de usuario de la tienda:

- **Administrador:** el dueño o encargado del negocio. Gestiona los usuarios del sistema, los productos y precios, revisa el inventario y supervisa todos los pedidos.
- **Vendedor:** la persona que atiende a los clientes. Registra clientes, toma pedidos, cambia su estado (pagado, enviado, cancelado) y registra entradas de mercancía.

### 1.3 Necesidad que resuelve

La tienda necesita una herramienta sencilla, accesible desde el navegador, que centralice la información de **clientes**, **productos e inventario** y **pedidos**, y que mantenga la coherencia entre ellos de forma automática: al crear un pedido se deben validar el cliente y los productos, tomar los precios vigentes, calcular el total y descontar el stock; al cancelarlo, el stock debe volver al inventario. Además, la solución debe poder desplegarse fácilmente en cualquier equipo, sin instalaciones complejas.

## 2. Objetivo general

Desarrollar una aplicación web basada en microservicios que permita gestionar clientes, inventario de productos y pedidos de una tienda, con persistencia de datos en MySQL y despliegue mediante Docker.

## 3. Objetivos específicos

1. Diseñar una base de datos relacional en MySQL con al menos cuatro tablas relacionadas mediante llaves foráneas (`cliente`, `producto`, `pedido`, `detalle_pedido`, `movimiento_inventario` y `usuario`), con un script de datos iniciales.
2. Implementar una API REST con operaciones CRUD completas para clientes, productos, movimientos de inventario, pedidos y usuarios, aplicando el patrón DTO + Service + Repository con Spring Web y Spring Data JPA.
3. Integrar los microservicios mediante el patrón **API Gateway** con Spring Cloud Gateway, incluyendo enrutamiento, validación de tokens JWT y comunicación REST entre servicios.
4. Contenerizar cada microservicio con su propio `Dockerfile` y orquestar el sistema completo con `docker-compose`, de modo que se levante con un solo comando.
5. Construir una interfaz web con Thymeleaf y Bootstrap que ofrezca menú de navegación, listados, formularios de registro y edición, y mensajes claros para el usuario.

## 4. Justificación

Elegimos la temática de una tienda con pedidos porque es un problema real y cercano: todos conocemos una tienda de barrio o un pequeño negocio que lleva sus cuentas en un cuaderno, y sabemos lo frecuente que es que no se sepa con certeza cuánto hay de un producto o cuánto debe un cliente. Al mismo tiempo, el dominio es lo bastante rico para aplicar todos los conceptos del curso: tiene entidades principales (clientes y productos), una entidad que las relaciona (el pedido y su detalle), un historial asociado a una de ellas (los movimientos de inventario) y reglas de negocio que cruzan varias entidades (validar stock, calcular totales, devolver mercancía).

La solución resuelve problemas concretos: mantiene el inventario sincronizado con las ventas, deja trazabilidad de cada entrada y salida, calcula los totales con los precios vigentes y permite consultar el estado de cada pedido desde cualquier equipo con navegador. La usarían el dueño de la tienda, que necesita control sobre el inventario y las ventas, y sus vendedores, que necesitan registrar pedidos rápido y sin errores.

Desde el punto de vista académico, dividir el sistema en microservicios nos permitió practicar decisiones de arquitectura reales: cómo separar responsabilidades, cómo comunicar servicios, cómo proteger el acceso con un punto único de entrada y cómo desplegar varios componentes de forma reproducible con Docker.

## 5. Patrón de microservicio utilizado

### 5.1 API Gateway

El patrón **API Gateway** consiste en poner un único punto de entrada delante de todos los microservicios. Los clientes (en nuestro caso el front-end) no conocen la ubicación de cada servicio: envían todas las peticiones al gateway y este decide a qué servicio reenviarlas. Además, el gateway es el lugar natural para resolver aspectos transversales como la autenticación, CORS, el registro de peticiones o la limitación de tráfico.

Lo implementamos en el módulo `api-gateway` con **Spring Cloud Gateway** (versión 2024.0, sobre Spring Boot 3.4 y WebFlux). Las rutas se declaran en `application.yml` usando el predicado `Path`:

| Ruta | Servicio destino |
|---|---|
| `/api/auth/**`, `/api/usuarios/**`, `/api/clientes/**` | `http://usuarios-service:8081` |
| `/api/productos/**`, `/api/inventario/**` | `http://inventario-service:8082` |
| `/api/pedidos/**` | `http://pedidos-service:8083` |

Sobre estas rutas aplicamos un **filtro global JWT** (`JwtAuthenticationFilter`, implementa `GlobalFilter`):

- Deja pasar sin token las rutas públicas `/api/auth/**` (login y registro).
- En el resto exige la cabecera `Authorization: Bearer <token>`; si falta o el token es inválido o está vencido responde **401** con el formato de error uniforme del sistema.
- Las rutas `/api/usuarios/**` solo se permiten a usuarios con rol `ADMIN` (si no, **403**).
- Reenvía el usuario y el rol a los microservicios en las cabeceras `X-Usuario` y `X-Rol`.

El token lo emite `usuarios-service` al iniciar sesión (librería jjwt 0.12, firma HMAC-SHA) y el gateway lo valida con el mismo secreto, que llega a ambos contenedores por la variable de entorno `JWT_SECRET`. Las contraseñas se guardan cifradas con **BCrypt**. También configuramos CORS globalmente en el gateway.

**Ventajas que obtuvimos con el patrón:**

- El front-end solo conoce una URL (`GATEWAY_URL`); podemos mover, dividir o escalar servicios sin cambiarlo.
- La seguridad se valida en un solo lugar en vez de repetir la lógica en cada servicio.
- Los microservicios internos quedan más simples y enfocados en su dominio.
- Facilita agregar después funciones transversales (limitación de peticiones, *circuit breaker*, métricas).

### 5.2 DTO + Service + Repository

Dentro de cada microservicio aplicamos la misma organización por capas, con los paquetes `controller`, `dto`, `entity`, `mapper`, `repository`, `service`, `client`, `exception` y `config`:

- **DTO:** los controladores nunca exponen entidades JPA. Reciben *records* de petición validados con Bean Validation (`@NotBlank`, `@Email`, `@Min`, `@DecimalMin`…) y devuelven *records* de respuesta. Los *mappers* convierten entre entidades y DTO.
- **Service:** interfaz + implementación con la lógica de negocio y las transacciones (`@Transactional`), por ejemplo el cálculo del total del pedido o la validación de stock.
- **Repository:** interfaces `JpaRepository` de Spring Data con consultas derivadas, consultas JPQL y `@EntityGraph` para evitar el problema N+1.
- **Errores:** un `@RestControllerAdvice` por servicio devuelve siempre `{timestamp, status, error, message, path}` con códigos 400, 401, 404, 409 y 503.

### 5.3 Comunicación síncrona REST entre servicios

`pedidos-service`, el servicio principal, necesita datos de los otros dos. Para eso usa `RestClient` (Spring 6.1) con las URL configuradas por variables de entorno (`USUARIOS_URL`, `INVENTARIO_URL`), que en Docker apuntan a los nombres de los contenedores. Los errores remotos (404, 409) se traducen a excepciones locales con el mismo significado, y si un servicio no responde se devuelve 503.

### 5.4 ¿Por qué no usamos Eureka?

El *Service Discovery* (Eureka) era opcional. Como todo el sistema corre en una red de Docker Compose, el DNS interno de Docker ya resuelve los nombres de los contenedores (`usuarios-service`, `inventario-service`…), así que el gateway puede apuntar directamente a ellos. Esto redujo un contenedor y bastante configuración. Eureka aportaría valor si tuviéramos varias instancias de un mismo servicio o despliegues dinámicos: los servicios se registrarían solos, el gateway haría balanceo de carga entre instancias (`lb://pedidos-service`) y se detectarían automáticamente las instancias caídas.

## 6. Arquitectura general

### 6.1 Diagrama de arquitectura

![Arquitectura general del sistema: front-end, API Gateway, tres microservicios de negocio y MySQL dentro de la red de Docker](img/arquitectura.png)

El sistema está formado por **seis contenedores** dentro de la red `tienda-net`. El navegador solo habla con `frontend-service`; este consume exclusivamente el API Gateway enviando el JWT guardado en la sesión; el gateway enruta a los tres servicios de negocio, y estos persisten en MySQL. La única comunicación directa entre servicios es la de `pedidos-service` hacia `usuarios-service` e `inventario-service`.

| Microservicio | Puerto | Rol | Tablas |
|---|---|---|---|
| `frontend-service` | 8080 | Interfaz web Thymeleaf | — |
| `api-gateway` | 8090 | Patrón API Gateway, filtro JWT | — |
| `usuarios-service` | 8081 | Usuarios, autenticación y clientes | `usuario`, `cliente` |
| `inventario-service` | 8082 | Productos e inventario | `producto`, `movimiento_inventario` |
| `pedidos-service` | 8083 | Servicio principal: pedidos | `pedido`, `detalle_pedido` |
| `mysql` | 3306 (3307 en el host) | Base de datos `tienda_db` | todas |

**Decisión sobre la base de datos.** Usamos un solo contenedor MySQL con la base `tienda_db` para que las llaves foráneas exigidas existan de verdad en la base de datos. Aun así respetamos la autonomía de cada servicio: cada uno accede por JPA únicamente a **sus** tablas y, cuando necesita datos de otro, los pide por REST. Por eso en `pedidos-service` los campos `clienteId` y `productoId` son simples `Long` validados remotamente, no relaciones JPA. En la sección de recomendaciones explicamos cómo evolucionaría esto en producción.

### 6.2 Modelo entidad-relación

![Modelo entidad-relación de la base de datos tienda_db](img/modelo_er.png)

| Exigencia del proyecto | Tabla |
|---|---|
| Tabla A (principal) | `cliente` |
| Tabla B (principal) | `producto` |
| Tabla C (FK a A y a B) | `pedido` (FK `cliente_id`) + `detalle_pedido` (FK `pedido_id`, FK `producto_id`) |
| Tabla D (FK a A o a B) | `movimiento_inventario` (FK `producto_id`) |
| Extra | `usuario` (autenticación); `cliente.usuario_id` es el vendedor asignado (FK opcional) |

El pedido relaciona al cliente (A) con los productos (B) a través de su detalle: un pedido pertenece a un cliente y tiene varias líneas, cada una apuntando a un producto con la cantidad, el precio unitario del momento y el subtotal. Guardar el precio en el detalle permite que los pedidos antiguos conserven su valor aunque luego cambie el precio del producto.

Las relaciones se ven en el código JPA:

- `Cliente` `@ManyToOne(optional = true)` → `Usuario`, y `Usuario` `@OneToMany(mappedBy = "usuario")` → clientes.
- `MovimientoInventario` `@ManyToOne` → `Producto`, y `Producto` `@OneToMany(mappedBy = "producto")` → movimientos (no se exponen en los DTO).
- `Pedido` `@OneToMany(mappedBy = "pedido", cascade = ALL, orphanRemoval = true)` → `DetallePedido`, y `DetallePedido` `@ManyToOne` → `Pedido`.

El esquema y los datos iniciales están en `database/init.sql`, que MySQL ejecuta automáticamente al crear el contenedor: 2 usuarios (con contraseñas cifradas con BCrypt), 8 clientes, 15 productos de cinco categorías, 10 movimientos de inventario y 6 pedidos con 17 líneas de detalle y totales coherentes. Los servicios usan `spring.jpa.hibernate.ddl-auto=none`, así que el esquema siempre viene del script.

### 6.3 Endpoints principales

Todos se consumen a través del gateway (`http://localhost:8090`).

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Inicia sesión y devuelve `{token, username, rol}` |
| POST | `/api/auth/register` | Registro público de usuarios con rol VENDEDOR |
| GET, POST, PUT, DELETE | `/api/usuarios[/{id}]` | CRUD de usuarios (solo ADMIN) |
| GET, POST, PUT, DELETE | `/api/clientes[/{id}]` | CRUD de clientes |
| GET | `/api/clientes/buscar?q=` | Búsqueda por nombre, documento o email |
| GET, POST, PUT, DELETE | `/api/productos[/{id}]` | CRUD de productos, filtros `categoria` y `nombre` |
| GET | `/api/productos/{id}/movimientos` | Historial de un producto |
| GET, POST | `/api/inventario/movimientos` | Listar y registrar ENTRADA, SALIDA o AJUSTE |
| DELETE | `/api/inventario/movimientos/{id}` | Eliminar movimiento revirtiendo su efecto |
| POST | `/api/inventario/descontar` | Descontar stock (lo usa pedidos-service; 409 sin stock) |
| GET | `/api/pedidos?estado=&clienteId=` | Listar pedidos con filtros |
| GET | `/api/pedidos/{id}` | Detalle con nombres de cliente y productos |
| POST | `/api/pedidos` | Crear pedido |
| PUT | `/api/pedidos/{id}` | Actualizar estado y observaciones |
| PATCH | `/api/pedidos/{id}/estado` | Cambiar solo el estado |
| DELETE | `/api/pedidos/{id}` | Eliminar (si estaba PENDIENTE devuelve el stock) |

En total el sistema ofrece CRUD completo sobre las cinco entidades de negocio, más que las tres exigidas.

### 6.4 Flujo de creación de un pedido

Cuando el vendedor confirma un pedido en la interfaz, ocurre lo siguiente:

1. `frontend-service` envía `POST /api/pedidos` al gateway con el JWT de la sesión y el cuerpo `{clienteId, observaciones, items:[{productoId, cantidad}]}`.
2. El gateway valida el token y reenvía la petición a `pedidos-service`.
3. `pedidos-service` valida que el cliente exista llamando a `usuarios-service` (`GET /api/clientes/{id}`); si no existe responde 404.
4. Agrupa las líneas repetidas del mismo producto y, para cada producto, consulta en `inventario-service` el precio vigente, si está activo y el stock disponible. Si algún producto no alcanza responde **409 "Stock insuficiente…"** sin guardar nada.
5. Calcula los subtotales y el total (clase `CalculadoraPedido`) y guarda el pedido con sus detalles en estado PENDIENTE.
6. Descuenta el stock de cada producto con `POST /api/inventario/descontar`; `inventario-service` bloquea la fila del producto, valida de nuevo y registra un movimiento **SALIDA** con el motivo `Pedido #id`.
7. Si algún descuento falla (por ejemplo, otra venta agotó el producto entre el paso 4 y el 6), se **compensa**: se devuelven con movimientos ENTRADA los descuentos ya hechos y se elimina el pedido. Es una versión sencilla del patrón *Saga*.
8. La respuesta llega al front-end, que muestra el detalle del pedido con el mensaje de éxito.

De forma similar, al **cancelar** un pedido o **eliminarlo** estando pendiente, `pedidos-service` devuelve las cantidades al inventario registrando movimientos de ENTRADA.

### 6.5 Interfaz web

El front-end (`frontend-service`) es una aplicación Spring MVC con Thymeleaf y Bootstrap 5 que consume **solo** el API Gateway. Guarda el JWT en la `HttpSession` después del login y un interceptor redirige al login si no hay sesión. Un fragmento de *layout* común aporta el menú de navegación (Inicio · Clientes · Productos · Inventario · Pedidos · Usuarios, este último solo para ADMIN · Cerrar sesión), los mensajes de éxito y error y el pie de página. Incluye:

- **Inicio:** tarjetas con el número de clientes, productos, pedidos y productos con stock bajo (menos de 5 unidades), últimos pedidos y productos por reponer.
- **Clientes:** listado con búsqueda, formulario de registro y edición, eliminación con confirmación.
- **Productos:** listado con filtro por categoría y búsqueda, resaltado del stock bajo, formulario de registro y edición.
- **Inventario:** historial de movimientos y formulario para registrar entradas, salidas y ajustes.
- **Pedidos:** listado con filtro por estado, formulario de nuevo pedido con líneas dinámicas (JavaScript sencillo que calcula subtotales y total), vista de detalle, cambio de estado y eliminación.
- **Usuarios** (ADMIN): listado y formulario de creación y edición.

### 6.6 Despliegue con Docker

Cada microservicio tiene un `Dockerfile` *multi-stage*: la primera etapa compila con `maven:3.9-eclipse-temurin-21` y la segunda ejecuta el `.jar` sobre `eclipse-temurin:21-jre` con un usuario sin privilegios. El `docker-compose.yml` de la raíz define los seis contenedores, la red `tienda-net`, un volumen nombrado para MySQL, *healthchecks* (`mysqladmin ping` para MySQL y Actuator `/actuator/health` para los servicios), dependencias de arranque con `condition: service_healthy` y `restart: on-failure`. Así, `docker compose up --build` levanta todo en el orden correcto: primero MySQL, luego los servicios de negocio, después el gateway y por último el front-end.

## 7. Conclusiones finales

### 7.1 Dificultades

- **Comunicación entre servicios:** al crear un pedido intervienen tres servicios. Tuvimos que decidir qué hacer cuando uno falla a mitad del proceso, lo que nos llevó a validar el stock antes de guardar y a implementar la compensación (devolver stock y eliminar el pedido). También tuvimos que traducir los errores remotos para que el usuario vea mensajes claros como "Stock insuficiente…".
- **Orden de arranque en Docker:** `depends_on` por sí solo no espera a que MySQL esté listo para recibir conexiones. Lo resolvimos con *healthchecks* y `condition: service_healthy`. Además, MySQL levanta un servidor temporal mientras ejecuta `init.sql`, por lo que el *healthcheck* usa `127.0.0.1` (TCP) para no marcarse como listo antes de tiempo.
- **Llaves foráneas entre servicios:** las tablas de pedidos referencian clientes y productos que pertenecen a otros servicios. Compartir la base permitió mantener las FK, pero obligó a no usar relaciones JPA entre servicios y a validar por REST. También descubrimos que insertar detalles de pedido mantiene bloqueos sobre las filas de producto referenciadas, por lo que separamos la transacción de guardado del descuento de stock para evitar bloqueos entre servicios.
- **JWT:** compartir el secreto entre `usuarios-service` y el gateway, manejar la expiración del token en el front-end (redirigir al login cuando el gateway responde 401) y restringir rutas por rol.

### 7.2 Aprendizajes

- Diseñar los límites de cada microservicio a partir del dominio: qué datos le pertenecen y qué debe pedir a otros.
- La utilidad del patrón API Gateway para centralizar la seguridad y ocultar la topología interna.
- La importancia de no exponer entidades y de validar con DTO, y de tener respuestas de error uniformes en todos los servicios.
- Usar Spring Data JPA con relaciones, `@EntityGraph`, bloqueos pesimistas y transacciones.
- Contenerizar aplicaciones Java con imágenes *multi-stage* y orquestarlas con Docker Compose de forma reproducible.
- Escribir pruebas unitarias con JUnit 5 y Mockito para la lógica crítica (cálculo de totales, validación de stock, filtro JWT).

### 7.3 Recomendaciones

- **Una base de datos por servicio** en producción, para lograr independencia real de despliegue y escalado; la integridad entre servicios se mantendría con validaciones y eventos en lugar de FK.
- **Service Discovery con Eureka** (o el de Kubernetes) si se necesitan varias instancias por servicio y balanceo de carga.
- **Circuit Breaker con Resilience4j** en las llamadas de `pedidos-service` para degradar con elegancia cuando otro servicio está caído.
- Pasar a **comunicación asíncrona** (RabbitMQ o Kafka) para eventos como "pedido creado" o "stock bajo", y formalizar la compensación con el patrón Saga.
- Ampliar las **pruebas automatizadas** (integración con Testcontainers, pruebas de contrato) y montar **CI/CD** (por ejemplo GitHub Actions que compile, pruebe y publique las imágenes).
- Seguridad adicional en producción: HTTPS, secretos fuera del código (Vault o *secrets* del orquestador), *refresh tokens* y auditoría de acciones.

## Anexos

### A. Instrucciones de ejecución

Requisito: Docker Desktop (incluye Docker Compose). Desde la raíz del repositorio:

```
git clone https://github.com/peregon03/KymbayaTechDev3.git
cd tienda-microservicios
docker compose up --build
```

Cuando `docker compose ps` muestre los seis contenedores como *healthy*, abrir **http://localhost:8080**. El API Gateway queda en http://localhost:8090 y MySQL en `localhost:3307`. Para detener: `docker compose down` (agregar `-v` para borrar los datos y recargar `init.sql`). La colección Postman está en `docs/postman/Tienda.postman_collection.json`.

### B. Credenciales de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| vendedor | vendedor123 | VENDEDOR |

### C. Repositorio

Código fuente: **https://github.com/peregon03/KymbayaTechDev3**

### D. Capturas del sistema funcionando

![Ejecución de docker-compose up: api-gateway en estado Healthy y frontend-service iniciado (Spring Boot 3.4.5, Java 21)](capturas/01_docker_compose_up_logs.png)

![Pantalla de inicio de sesión de Kymbaya Tech](capturas/02_login.png)

![Panel principal: totales de clientes, productos y pedidos, alertas de stock bajo y últimos pedidos](capturas/03_dashboard.png)

![Menú de navegación desplegado: Inicio, Clientes, Productos, Inventario, Pedidos y Usuarios (rol ADMIN)](capturas/04_menu_navegacion.png)

![Listado de clientes con búsqueda y acciones (CRUD)](capturas/05_clientes_listado.png)

![Listado de productos con filtro por categoría y resaltado de stock bajo](capturas/07_productos_listado.png)

![Listado de pedidos con filtro por estado](capturas/10_pedidos_listado.png)

![Detalle del pedido: líneas, subtotales, total y actualización de estado](capturas/12_pedido_detalle.png)

![Endpoint /actuator/health del API Gateway (puerto 8090) con estado UP](capturas/13_gateway_health.png)

![Postman: POST /api/auth/login por el gateway devuelve el token JWT (200)](capturas/14_api_login_token.png)

![Postman: GET /api/productos sin token — 401 Unauthorized desde el filtro JWT del gateway](capturas/15_api_sin_token_401.png)

![Postman: GET /api/productos con Bearer Token — 200 con el listado en JSON](capturas/16_api_con_token_200.png)

![Consultas SELECT en MySQL (contenedor tienda-mysql): tablas con los datos iniciales y llaves foráneas](capturas/17_mysql_tablas.png)
