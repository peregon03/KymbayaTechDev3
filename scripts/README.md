# Scripts de apoyo

## 1. Capturas del sistema funcionando

Con el sistema levantado (`docker compose up --build` y los 6 contenedores *healthy*):

```bash
cd scripts
npm install
npx playwright install chromium
cd ..
node scripts/capturas.js
```

Genera en `docs/capturas/` (1366×768):

| Archivo | Contenido |
|---|---|
| `01_docker_compose_ps.png` | `docker compose ps` con los 6 contenedores |
| `02_login.png`, `03_dashboard.png` | Login y panel principal con menú |
| `04_clientes_lista.png`, `05_clientes_form.png` | Listado y formulario de clientes |
| `06_productos_lista.png`, `07_productos_form.png` | Listado y formulario de productos |
| `08_inventario.png` | Movimientos de inventario |
| `09_pedidos_lista.png`, `10_pedidos_form.png`, `11_pedido_detalle.png` | Pedidos: listado, nuevo pedido (lo crea) y detalle |
| `12_gateway_con_token.png`, `13_gateway_sin_token.png` | Gateway: 200 con token y 401 sin token |
| `14_mysql_tablas.png` | `SELECT` de cada tabla en MySQL |

> El script crea un pedido de demostración (cliente 1, productos 1 y 6). Para volver a los datos iniciales: `docker compose down -v && docker compose up --build`.

## 2. Documento PDF

```bash
node scripts/generar-pdf.js
```

No necesita instalar nada más (usa Node 18+ y Microsoft Edge o Google Chrome en modo *headless*):

1. Convierte `docs/fuente/arquitectura.svg` y `docs/fuente/modelo_er.svg` a `docs/img/*.png`.
2. Convierte `docs/Proyecto_Final_Tienda_Microservicios.md` (fuente editable) a HTML con portada, índice y numeración de páginas.
3. Imprime `docs/Proyecto_Final_Tienda_Microservicios.pdf`.

Las capturas que aún no existan en `docs/capturas/` aparecen en el PDF como recuadros **[CAPTURA PENDIENTE: …]**. Después de tomar las capturas basta con volver a ejecutar el script.
