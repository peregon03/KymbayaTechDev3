#!/usr/bin/env node
/*
 * Genera el documento PDF del proyecto sin dependencias externas:
 *   1. Convierte los diagramas SVG de docs/fuente/ a PNG en docs/img/ (navegador headless).
 *   2. Convierte docs/Proyecto_Final_Tienda_Microservicios.md a HTML (portada, indice, estilos de impresion).
 *   3. Imprime el HTML a docs/Proyecto_Final_Tienda_Microservicios.pdf con Edge/Chrome headless.
 *
 * Uso:  node scripts/generar-pdf.js
 * Requiere Node 18+ y Microsoft Edge o Google Chrome. Ruta personalizada: variable NAVEGADOR.
 */
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');
const { pathToFileURL } = require('url');

const RAIZ = path.resolve(__dirname, '..');
const DOCS = path.join(RAIZ, 'docs');
const MD = path.join(DOCS, 'Proyecto_Final_Tienda_Microservicios.md');
const HTML = path.join(DOCS, 'fuente', 'documento.html');
const PDF = path.join(DOCS, 'Proyecto_Final_Tienda_Microservicios.pdf');

function buscarNavegador() {
    const candidatos = [
        process.env.NAVEGADOR,
        'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
        'C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe',
        'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
        '/usr/bin/google-chrome', '/usr/bin/chromium', '/usr/bin/chromium-browser', '/usr/bin/microsoft-edge',
        '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
        '/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge',
    ].filter(Boolean);
    const encontrado = candidatos.find((c) => fs.existsSync(c));
    if (!encontrado) {
        throw new Error('No se encontro Edge ni Chrome. Defina la variable NAVEGADOR con la ruta del ejecutable.');
    }
    return encontrado;
}

function navegador(bin, args) {
    const perfil = path.join(require('os').tmpdir(), 'tienda-pdf-perfil');
    execFileSync(bin, ['--headless', '--disable-gpu', '--no-first-run', '--hide-scrollbars',
        `--user-data-dir=${perfil}`, ...args], { stdio: 'ignore', timeout: 120000 });
}

// ---------------------------------------------------------------- 1. diagramas
function renderizarDiagramas(bin) {
    const diagramas = [
        { svg: 'arquitectura.svg', png: 'arquitectura.png', w: 1200, h: 800 },
        { svg: 'modelo_er.svg', png: 'modelo_er.png', w: 1200, h: 760 },
    ];
    fs.mkdirSync(path.join(DOCS, 'img'), { recursive: true });
    for (const d of diagramas) {
        const origen = path.join(DOCS, 'fuente', d.svg);
        const destino = path.join(DOCS, 'img', d.png);
        navegador(bin, [`--window-size=${d.w},${d.h}`, `--screenshot=${destino}`, '--default-background-color=FFFFFFFF',
            pathToFileURL(origen).href]);
        console.log('  imagen:', path.relative(RAIZ, destino));
    }
}

// ---------------------------------------------------------------- 2. markdown -> html
const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

function inline(texto) {
    let t = esc(texto);
    const codigos = [];
    t = t.replace(/`([^`]+)`/g, (_, c) => { codigos.push(c); return `\u0000${codigos.length - 1}\u0000`; });
    t = t.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
    t = t.replace(/(^|[^*])\*([^*\s][^*]*)\*/g, '$1<em>$2</em>');
    t = t.replace(/\[ENLACE DEL REPOSITORIO PENDIENTE\]/g, '<mark class="pendiente">[ENLACE DEL REPOSITORIO PENDIENTE]</mark>');
    t = t.replace(/\[([^\]]+)\]\((https?:[^)]+)\)/g, '<a href="$2">$1</a>');
    t = t.replace(/\u0000(\d+)\u0000/g, (_, i) => `<code>${codigos[Number(i)]}</code>`);
    return t;
}

function slug(texto) {
    return texto.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '')
        .replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
}

function convertir(md) {
    const lineas = md.replace(/\r/g, '').split('\n');
    const html = [];
    const indice = [];
    let figura = 0;
    let i = 0;

    const esTabla = (l) => /^\s*\|.*\|\s*$/.test(l);
    const celdas = (l) => l.trim().replace(/^\||\|$/g, '').split('|').map((c) => c.trim());

    while (i < lineas.length) {
        const l = lineas[i];

        if (/^```/.test(l)) {
            const bloque = [];
            i++;
            while (i < lineas.length && !/^```/.test(lineas[i])) bloque.push(lineas[i++]);
            i++;
            html.push(`<pre><code>${inline(bloque.join('\n')).replace(/<\/?(strong|em|code)>/g, '')}</code></pre>`);
            continue;
        }

        const h = /^(#{2,4})\s+(.*)$/.exec(l);
        if (h) {
            const nivel = h[1].length;
            const id = slug(h[2]);
            if (nivel <= 3) indice.push({ nivel, texto: h[2], id });
            const clase = nivel === 2 ? ' class="seccion"' : '';
            html.push(`<h${nivel} id="${id}"${clase}>${inline(h[2])}</h${nivel}>`);
            i++;
            continue;
        }

        const img = /^!\[([^\]]*)\]\(([^)]+)\)\s*$/.exec(l);
        if (img) {
            figura++;
            const ruta = path.join(DOCS, img[2]);
            const pie = `<figcaption>Figura ${figura}. ${inline(img[1])}</figcaption>`;
            if (fs.existsSync(ruta)) {
                html.push(`<figure><img src="${pathToFileURL(ruta).href}" alt="${esc(img[1])}">${pie}</figure>`);
            } else {
                html.push(`<figure><div class="captura-pendiente">[CAPTURA PENDIENTE: ${esc(img[1])}]<br>` +
                    `<small>${esc(img[2])} – generar con scripts/capturas.js</small></div>${pie}</figure>`);
            }
            i++;
            continue;
        }

        if (esTabla(l) && i + 1 < lineas.length && /^\s*\|[\s:|-]+\|\s*$/.test(lineas[i + 1])) {
            const cab = celdas(l);
            i += 2;
            const filas = [];
            while (i < lineas.length && esTabla(lineas[i])) filas.push(celdas(lineas[i++]));
            html.push('<table><thead><tr>' + cab.map((c) => `<th>${inline(c)}</th>`).join('') + '</tr></thead><tbody>' +
                filas.map((f) => '<tr>' + f.map((c) => `<td>${inline(c)}</td>`).join('') + '</tr>').join('') +
                '</tbody></table>');
            continue;
        }

        if (/^\s*[-*]\s+/.test(l)) {
            const items = [];
            while (i < lineas.length && /^\s*[-*]\s+/.test(lineas[i])) items.push(lineas[i++].replace(/^\s*[-*]\s+/, ''));
            html.push('<ul>' + items.map((t) => `<li>${inline(t)}</li>`).join('') + '</ul>');
            continue;
        }

        if (/^\s*\d+\.\s+/.test(l)) {
            const items = [];
            while (i < lineas.length && /^\s*\d+\.\s+/.test(lineas[i])) items.push(lineas[i++].replace(/^\s*\d+\.\s+/, ''));
            html.push('<ol>' + items.map((t) => `<li>${inline(t)}</li>`).join('') + '</ol>');
            continue;
        }

        if (l.trim() === '') { i++; continue; }

        const parrafo = [];
        while (i < lineas.length && lineas[i].trim() !== '' && !/^(#{2,4}\s|```|!\[|\s*[-*]\s|\s*\d+\.\s)/.test(lineas[i])
            && !esTabla(lineas[i])) {
            parrafo.push(lineas[i++]);
        }
        html.push(`<p>${inline(parrafo.join(' '))}</p>`);
    }
    return { cuerpo: html.join('\n'), indice };
}

function leerMetadatos(md) {
    const m = /^---\n([\s\S]*?)\n---\n/.exec(md.replace(/\r/g, ''));
    const datos = {};
    if (m) {
        for (const linea of m[1].split('\n')) {
            const p = linea.indexOf(':');
            if (p > 0) datos[linea.slice(0, p).trim()] = linea.slice(p + 1).trim();
        }
    }
    return { datos, resto: m ? md.replace(/\r/g, '').slice(m[0].length) : md };
}

function construirHtml() {
    const { datos, resto } = leerMetadatos(fs.readFileSync(MD, 'utf8'));
    const { cuerpo, indice } = convertir(resto);
    const integrantes = (datos.integrantes || '').split('|').map((s) => `<div>${esc(s.trim())}</div>`).join('');
    const toc = indice.map((e) => `<li class="n${e.nivel}"><a href="#${e.id}">${inline(e.texto)}</a></li>`).join('');

    return `<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><title>${esc(datos.titulo || 'Proyecto final')}</title>
<style>
  @page { size: Letter; margin: 2.5cm 2.3cm 2.3cm 2.5cm;
          @bottom-center { content: counter(page); font: 10pt 'Segoe UI', Arial, sans-serif; color: #555; }
          @top-right { content: "Sistema de gestión de tienda y pedidos – Desarrollo de Software III"; font: 8.5pt 'Segoe UI', Arial, sans-serif; color: #888; } }
  @page :first { @bottom-center { content: none; } @top-right { content: none; } }
  body { font-family: 'Segoe UI', Calibri, Arial, sans-serif; font-size: 11.5pt; line-height: 1.5; color: #1a1a1a; text-align: justify; }
  .portada { height: 22cm; display: flex; flex-direction: column; justify-content: space-between; text-align: center; page-break-after: always; }
  .portada .inst { font-size: 15pt; font-weight: 600; line-height: 1.6; }
  .portada .titulo { font-size: 22pt; font-weight: 700; color: #1e3a8a; margin: 0 1cm; line-height: 1.3; }
  .portada .sub { font-size: 12pt; color: #444; margin-top: .4cm; }
  .portada .bloque { font-size: 12pt; line-height: 1.7; }
  .portada .etq { font-weight: 700; margin-top: .4cm; }
  .indice { page-break-after: always; }
  .indice h1 { font-size: 17pt; color: #1e3a8a; border-bottom: 2px solid #1e3a8a; padding-bottom: 4px; }
  .indice ul { list-style: none; padding: 0; }
  .indice li { margin: 4px 0; }
  .indice li.n3 { margin-left: 1cm; font-size: 10.5pt; }
  .indice a { color: #1a1a1a; text-decoration: none; }
  h2 { font-size: 16pt; color: #1e3a8a; border-bottom: 2px solid #1e3a8a; padding-bottom: 3px; margin-top: 0; }
  h2.seccion { page-break-before: always; }
  h3 { font-size: 13pt; color: #1e40af; margin-top: 18px; page-break-after: avoid; }
  h4 { font-size: 11.5pt; page-break-after: avoid; }
  p { margin: 6px 0 8px; orphans: 3; widows: 3; }
  ul, ol { margin: 4px 0 8px; } li { margin: 2px 0; }
  table { border-collapse: collapse; width: 100%; margin: 10px 0 14px; font-size: 10pt; text-align: left; page-break-inside: avoid; }
  th { background: #1e3a8a; color: #fff; padding: 5px 7px; }
  td { border-bottom: 1px solid #d0d7e2; padding: 4px 7px; vertical-align: top; }
  tr:nth-child(even) td { background: #f3f6fb; }
  code { font-family: Consolas, 'Courier New', monospace; font-size: 9.5pt; background: #eef2f7; padding: 0 3px; border-radius: 3px; }
  pre { background: #0f172a; color: #e2e8f0; padding: 10px 12px; border-radius: 6px; font-size: 9.5pt; white-space: pre-wrap; text-align: left; }
  pre code { background: none; color: inherit; padding: 0; }
  figure { margin: 12px 0 16px; text-align: center; page-break-inside: avoid; }
  figure img { max-width: 100%; max-height: 15cm; border: 1px solid #d0d7e2; }
  figcaption { font-size: 9.5pt; color: #444; font-style: italic; margin-top: 4px; }
  .captura-pendiente { border: 2px dashed #d97706; background: #fffbeb; color: #92400e; padding: 1.2cm .5cm; font-weight: 700; }
  mark.pendiente { background: #fde68a; padding: 0 3px; font-weight: 700; }
</style></head>
<body>
<section class="portada">
  <div class="inst">${esc(datos.universidad || '')}<br>${esc(datos.programa || '')}<br>${esc(datos.materia || '')}</div>
  <div><div class="titulo">${esc(datos.titulo || '')}</div><div class="sub">Proyecto final</div></div>
  <div class="bloque"><div class="etq">Integrantes</div>${integrantes}
    <div class="etq">Docente</div><div>${esc(datos.docente || '')}</div></div>
  <div class="bloque">${esc(datos.lugar_fecha || '')}</div>
</section>
<section class="indice"><h1>Índice</h1><ul>${toc}</ul></section>
${cuerpo}
</body></html>`;
}

// ---------------------------------------------------------------- main
function main() {
    const bin = buscarNavegador();
    console.log('Navegador:', bin);
    renderizarDiagramas(bin);
    fs.writeFileSync(HTML, construirHtml(), 'utf8');
    console.log('  html:', path.relative(RAIZ, HTML));
    navegador(bin, ['--no-pdf-header-footer', '--print-to-pdf-no-header', `--print-to-pdf=${PDF}`,
        '--virtual-time-budget=5000', pathToFileURL(HTML).href]);
    console.log('  pdf:', path.relative(RAIZ, PDF));
}

main();
