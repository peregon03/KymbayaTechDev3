// Formulario de nuevo pedido: agrega/quita lineas y calcula subtotales y total en el navegador.
// El total definitivo lo calcula pedidos-service con los precios vigentes en inventario-service.
document.addEventListener('DOMContentLoaded', function () {
    const tbody = document.querySelector('#lineas tbody');
    const plantilla = document.getElementById('plantilla-linea');
    const totalEl = document.getElementById('total');
    const formato = new Intl.NumberFormat('es-CO', {style: 'currency', currency: 'COP', maximumFractionDigits: 0});

    function recalcular() {
        let total = 0;
        tbody.querySelectorAll('tr').forEach(function (fila) {
            const opcion = fila.querySelector('select.producto').selectedOptions[0];
            const inputCantidad = fila.querySelector('input.cantidad');
            const seleccionado = opcion && opcion.value;
            const precio = seleccionado ? parseFloat(opcion.dataset.precio) : 0;
            const stock = seleccionado ? parseInt(opcion.dataset.stock, 10) : null;
            const cantidad = parseInt(inputCantidad.value, 10) || 0;
            const subtotal = precio * cantidad;

            fila.querySelector('.stock').textContent = seleccionado ? stock : '-';
            fila.querySelector('.precio').textContent = seleccionado ? formato.format(precio) : '-';
            fila.querySelector('.subtotal').textContent = seleccionado ? formato.format(subtotal) : '-';
            inputCantidad.classList.toggle('is-invalid', seleccionado && cantidad > stock);
            total += subtotal;
        });
        totalEl.textContent = formato.format(total);
    }

    function agregarLinea() {
        const fila = plantilla.content.firstElementChild.cloneNode(true);
        tbody.appendChild(fila);
        recalcular();
    }

    document.getElementById('agregar-linea').addEventListener('click', agregarLinea);
    tbody.addEventListener('change', recalcular);
    tbody.addEventListener('input', recalcular);
    tbody.addEventListener('click', function (e) {
        const boton = e.target.closest('.quitar');
        if (!boton) {
            return;
        }
        if (tbody.rows.length > 1) {
            boton.closest('tr').remove();
        }
        recalcular();
    });

    document.getElementById('form-pedido').addEventListener('submit', function (e) {
        const invalida = tbody.querySelector('input.cantidad.is-invalid');
        if (invalida && !confirm('Hay cantidades mayores al stock disponible. ¿Enviar de todas formas?')) {
            e.preventDefault();
        }
    });

    if (tbody.rows.length === 0) {
        agregarLinea();
    } else {
        recalcular();
    }
});
