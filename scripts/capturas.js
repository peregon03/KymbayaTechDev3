#!/usr/bin/env node
/*
 * Toma automaticamente las capturas del sistema funcionando (docs/capturas/*.png).
 * Requisitos: sistema levantado con `docker compose up --build` y dependencias instaladas:
 *     cd scripts && npm install && npx playwright install chromium
 * Uso (desde la raiz del repositorio):
 *     node scripts/capturas.js
 * Variables opcionales: FRONT_URL (http://localhost:8080), GATEWAY_URL (http://localhost:8090)
 */
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');
const { chromium } = require('playwright');

const RAIZ = path.resolve(__dirname, '..');
const SALIDA = path.join(RAIZ, 'docs', 'capturas');
const FRONT = process.env.FRONT_URL || 'http://localhost:8080';
const GATEWAY = process.env.GATEWAY_URL || 'http://localhost:8090';
const VIEWPORT = { width: 1366, height: 768 };

fs.mkdirSync(SALIDA, { recursive: true });

function ejecutar(cmd) {
    try {
        return execSync(cmd, { cwd: RAIZ, encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'] });
    } catch (e) {
        return (e.stdout || '') + (e.stderr || '') || String(e);
    }
}

const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

/** Pagina estilo terminal para convertir texto (salida de comandos) en imagen. */
function terminal(titulo, comando, salida) {
    return `<!DOCTYPE html><html><head><meta charset="utf-8"><style>
      body { margin: 0; background: #1e1e1e; font-family: Consolas, 'Cascadia Mono', monospace; }
      .barra { background: #323233; color: #ccc; padding: 8px 14px; font: 13px 'Segoe UI', Arial, sans-serif; }
      pre { color: #d4d4d4; padding: 14px 18px; margin: 0; font-size: 13px; line-height: 1.45; white-space: pre-wrap; }
      .cmd { color: #4ec9b0; }
    </style></head><body><div class="barra">${esc(titulo)}</div>
    <pre><span class="cmd">$ ${esc(comando)}</span>\n${esc(salida)}</pre></body></html>`;
}

async function capturaTexto(page, archivo, titulo, comando, salida) {
    await page.setContent(terminal(titulo, comando, salida));
    await page.screenshot({ path: path.join(SALIDA, archivo), fullPage: true });
    console.log('  ', archivo);
}

async function captura(page, archivo, opciones = {}) {
    await page.waitForLoadState('networkidle').catch(() => {});
    await page.screenshot({ path: path.join(SALIDA, archivo), fullPage: opciones.fullPage ?? false });
    console.log('  ', archivo);
}

async function main() {
    const browser = await chromium.launch();
    const contexto = await browser.newContext({ viewport: VIEWPORT, locale: 'es-CO' });
    const page = await contexto.newPage();
    const terminalPage = await contexto.newPage();

    console.log('Capturas en', SALIDA);

    // 1. Contenedores
    const ps = ejecutar('docker compose ps --format "table {{.Name}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"');
    await capturaTexto(terminalPage, '01_docker_compose_ps.png', 'Terminal – tienda-microservicios', 'docker compose ps', ps);

    // 2-3. Login y dashboard
    await page.goto(`${FRONT}/login`);
    await captura(page, '02_login.png');
    await page.fill('#username', 'admin');
    await page.fill('#password', 'admin123');
    await Promise.all([page.waitForNavigation(), page.click('button[type=submit]')]);
    await captura(page, '03_dashboard.png');

    // 4-5. Clientes
    await page.goto(`${FRONT}/clientes`);
    await captura(page, '04_clientes_lista.png');
    await page.goto(`${FRONT}/clientes/nuevo`);
    await page.fill('#nombre', 'Paula');
    await page.fill('#apellido', 'Restrepo Díaz');
    await page.fill('#documento', '1143999888');
    await page.fill('#email', 'paula.restrepo@gmail.com');
    await page.fill('#telefono', '3001112233');
    await page.fill('#direccion', 'Calle 9 # 40-10, Cali');
    await captura(page, '05_clientes_form.png');

    // 6-7. Productos
    await page.goto(`${FRONT}/productos`);
    await captura(page, '06_productos_lista.png');
    await page.goto(`${FRONT}/productos/1/editar`);
    await captura(page, '07_productos_form.png');

    // 8. Inventario
    await page.goto(`${FRONT}/inventario`);
    await captura(page, '08_inventario.png');

    // 9-11. Pedidos
    await page.goto(`${FRONT}/pedidos`);
    await captura(page, '09_pedidos_lista.png');
    await page.goto(`${FRONT}/pedidos/nuevo`);
    await page.selectOption('#clienteId', '1');
    await page.locator('#lineas tbody tr').nth(0).locator('select').selectOption('1');
    await page.locator('#lineas tbody tr').nth(0).locator('input.cantidad').fill('2');
    await page.click('#agregar-linea');
    await page.locator('#lineas tbody tr').nth(1).locator('select').selectOption('6');
    await page.locator('#lineas tbody tr').nth(1).locator('input.cantidad').fill('3');
    await page.fill('#observaciones', 'Pedido de demostración');
    await captura(page, '10_pedidos_form.png');
    await Promise.all([page.waitForNavigation(), page.click('#form-pedido button[type=submit]')]);
    await captura(page, '11_pedido_detalle.png');

    // 12-13. Gateway con y sin token
    const login = await fetch(`${GATEWAY}/api/auth/login`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: 'admin', password: 'admin123' }),
    }).then((r) => r.json());
    const conToken = await fetch(`${GATEWAY}/api/productos?categoria=Bebidas`, {
        headers: { Authorization: `Bearer ${login.token}` },
    });
    const cuerpoConToken = JSON.stringify(await conToken.json(), null, 2);
    await capturaTexto(terminalPage, '12_gateway_con_token.png', 'API Gateway – petición con JWT',
        `curl -H "Authorization: Bearer <token>" ${GATEWAY}/api/productos?categoria=Bebidas`,
        `HTTP/1.1 ${conToken.status}\n\n${cuerpoConToken}`);
    const sinToken = await fetch(`${GATEWAY}/api/productos`);
    await capturaTexto(terminalPage, '13_gateway_sin_token.png', 'API Gateway – petición sin token',
        `curl -i ${GATEWAY}/api/productos`,
        `HTTP/1.1 ${sinToken.status}\n\n${JSON.stringify(await sinToken.json(), null, 2)}`);

    // 14. Tablas de MySQL
    const consultas = [
        'SELECT id, username, rol, activo FROM usuario',
        'SELECT id, nombre, apellido, documento, usuario_id FROM cliente',
        'SELECT id, codigo, nombre, categoria, precio, stock FROM producto',
        'SELECT id, producto_id, tipo, cantidad, motivo FROM movimiento_inventario ORDER BY id DESC LIMIT 12',
        'SELECT id, cliente_id, estado, total FROM pedido',
        'SELECT id, pedido_id, producto_id, cantidad, precio_unitario, subtotal FROM detalle_pedido',
    ];
    const sql = consultas.join('; ') + ';';
    const salidaSql = ejecutar(`docker exec tienda-mysql mysql -utienda -ptienda123 tienda_db -t -e "${sql}"`)
        .replace(/mysql: \[Warning\].*\n/g, '');
    await capturaTexto(terminalPage, '14_mysql_tablas.png', 'MySQL – tienda_db',
        'docker exec tienda-mysql mysql -utienda -p tienda_db -t -e "SELECT ... FROM <cada tabla>"', salidaSql);

    await browser.close();
    console.log('Listo. Regenere el PDF con: node scripts/generar-pdf.js');
}

main().catch((e) => {
    console.error(e);
    process.exit(1);
});
