function cargarAlertasPagosPendientes() {
    $.ajax({
        url: "/alertasPagosPendientes",
        type: "GET",
        success: function (alertas) {
            const alertaElement = document.getElementById('alertasPagosPendientes');

            if (alertas && alertas.length > 0) {
                let totalSaldo = 0;
                let alertaMasCritica = null;
                let clientesUnicos = new Set();

                // Agrupar por cliente
                const agrupadosPorCliente = [];
                const mapaClientes = {};

                alertas.forEach(alerta => {
                    totalSaldo += alerta.SALDO_PENDIENTE || 0;
                    clientesUnicos.add(alerta.ID_CLIENTE);

                    if (!alertaMasCritica || (alerta.Prioridad > alertaMasCritica.Prioridad)) {
                        alertaMasCritica = alerta;
                    }

                    if (!mapaClientes[alerta.ID_CLIENTE]) {
                        mapaClientes[alerta.ID_CLIENTE] = [];
                    }
                    mapaClientes[alerta.ID_CLIENTE].push(alerta);
                });

                // Crear estructura de carrusel
                Object.keys(mapaClientes).forEach((idCliente, index) => {
                    const alertasCliente = mapaClientes[idCliente];
                    const primera = alertasCliente[0];

                    let totalDeudaCliente = alertasCliente.reduce((sum, a) => sum + (a.SALDO_PENDIENTE || 0), 0);
                    let prioridadMax = Math.max(...alertasCliente.map(a => a.Prioridad || 0));

                    agrupadosPorCliente.push({
                        Cliente: primera.Cliente,
                        DeudaTotal: totalDeudaCliente,
                        Prioridad: prioridadMax,
                        NivelAlerta: primera.NivelAlerta,
                        Servicios: alertasCliente.map(a => a.NOMBRE_SERVICIO).join(', '),
                        AccionRecomendada: primera.AccionRecomendada
                    });
                });

                let colorAlerta = alertaMasCritica?.NivelAlerta === 'CRÍTICO' ? 'danger' : 'warning';

                // Crear slides del carrusel
                let slidesHtml = agrupadosPorCliente.map((cliente, index) => `
                    <div class="carousel-item ${index === 0 ? 'active' : ''}">
                        <div class="p-3 border-left border-${colorAlerta} border-4 bg-light rounded">
                            <h6 class="mb-2">
                                <i class="fas fa-user text-${colorAlerta}"></i>
                                ${cliente.Cliente}
                            </h6>
                            <p class="mb-1"><strong>Servicios:</strong> ${cliente.Servicios}</p>
                            <p class="mb-1"><strong>Deuda Total:</strong> $${cliente.DeudaTotal.toFixed(2)}</p>
                            <p class="mb-1"><strong>Prioridad:</strong> ${cliente.Prioridad}</p>
                            <div class="p-2 bg-${colorAlerta}-subtle rounded small text-muted">
                                <strong>Acción Recomendada:</strong> ${cliente.AccionRecomendada}
                            </div>
                        </div>
                    </div>
                `).join('');

                // Estructura general de alerta
                alertaElement.className = `alert alert-${colorAlerta} mb-4 alerta-persistente`;
                alertaElement.style.display = 'block';

                alertaElement.innerHTML = `
                    <div class="d-flex justify-content-between align-items-start">
                        <div class="flex-grow-1">
                            <div class="d-flex align-items-center mb-2">
                                <i class="fas fa-exclamation-triangle fa-lg text-${colorAlerta} mr-2"></i>
                                <div>
                                    <h5 class="alert-title mb-1">Estado de Cuentas Pendientes</h5>
                                    <p class="text-muted mb-0 small">Resumen financiero actual</p>
                                </div>
                            </div>

                            <div class="row mb-2">
                                <div class="col-md-4">
                                    <div class="metric-card p-3 rounded text-center bg-white shadow-sm">
                                        <div class="small text-muted">Total Pendiente</div>
                                        <div class="font-weight-bold text-${colorAlerta} h5 mb-0">$${totalSaldo.toFixed(2)}</div>
                                    </div>
                                </div>
                                <div class="col-md-4">
                                    <div class="metric-card p-3 rounded text-center bg-white shadow-sm">
                                        <div class="small text-muted">Cuentas Pendientes</div>
                                        <div class="font-weight-bold h5 mb-0">${alertas.length}</div>
                                    </div>
                                </div>
                                <div class="col-md-4">
                                    <div class="metric-card p-3 rounded text-center bg-white shadow-sm">
                                        <div class="small text-muted">Clientes con Deuda</div>
                                        <div class="font-weight-bold h5 mb-0">${clientesUnicos.size}</div>
                                    </div>
                                </div>
                            </div>

                            <div id="carouselClientes" class="carousel slide" data-ride="carousel" data-interval="6000">
                                <div class="carousel-inner">
                                    ${slidesHtml}
                                </div>
                                ${agrupadosPorCliente.length > 1 ? `
                                <a class="carousel-control-prev" href="#carouselClientes" role="button" data-slide="prev">
                                    <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                                    <span class="sr-only">Anterior</span>
                                </a>
                                <a class="carousel-control-next" href="#carouselClientes" role="button" data-slide="next">
                                    <span class="carousel-control-next-icon" aria-hidden="true"></span>
                                    <span class="sr-only">Siguiente</span>
                                </a>` : ''}
                            </div>
                        </div>

                        <button type="button" class="close ml-3 mt-1" onclick="ocultarAlerta()">&times;</button>
                    </div>
                `;

                // Inicialización del carrusel con jQuery (Bootstrap 4)
                $('#carouselClientes').carousel({
                    interval: 6000,
                    pause: 'hover',
                    ride: 'carousel'
                });

            } else {
                alertaElement.style.display = 'none';
            }

            // Cargar inventario bajo después
            if (typeof cargarAlertasInventarioBajo === 'function') {
                cargarAlertasInventarioBajo();
            }
        },
        error: function (error) {
            console.error("Error al obtener pagos pendientes:", error);
            document.getElementById('alertasPagosPendientes').style.display = 'none';
            if (typeof cargarAlertasInventarioBajo === 'function') {
                cargarAlertasInventarioBajo();
            }
        }
    });
}



function cargarAlertasInventarioBajo() {
    $.ajax({
        url: "inventario/alertasInventarioBajo",
        type: "GET",
        success: function (alertas) {
            const alertaElement = document.getElementById('alertasInventarioBajo');

            if (alertas && alertas.length > 0) {
                alertaElement.className = 'alert mb-4 alerta-persistente b rounded-3';
                alertaElement.style.display = 'block';

                let productosHTML = alertas.map(a => {
                    const stockBgColor = a.STOCK_ACTUAL === 0 ? '#fef2f2' : '#fef3c7';
                    const stockTextColor = a.STOCK_ACTUAL === 0 ? '#dc2626' : '#d97706';

                    return `
                    <tr style="transition: background-color 0.15s ease;">
                        <td style="padding: 16px; color: #111827; font-size: 14px; font-weight: 500; border-bottom: 1px solid #f3f4f6;">
                            ${a.PRODUCTO}
                        </td>
                        <td style="padding: 16px; font-size: 14px; border-bottom: 1px solid #f3f4f6;">
                            <span style="display: inline-block; padding: 4px 10px; background: #f3f4f6; color: #6b7280; border-radius: 6px; font-size: 13px; font-weight: 500;">
                                ${a.CATEGORIA}
                            </span>
                        </td>
                        <td style="padding: 16px; text-align: center; border-bottom: 1px solid #f3f4f6;">
                            <span style="display: inline-flex; align-items: center; justify-content: center; min-width: 40px; padding: 6px 12px; border-radius: 6px; font-weight: 600; font-size: 14px; background: ${stockBgColor}; color: ${stockTextColor};">
                                ${a.STOCK_ACTUAL}
                            </span>
                        </td>
                        <td style="padding: 16px; text-align: center; color: #9ca3af; font-weight: 500; font-size: 14px; border-bottom: 1px solid #f3f4f6;">
                            ${a.STOCK_MINIMO}
                        </td>
                    </tr>
                `;
                }).join('');

                alertaElement.innerHTML = `
                    <div class="d-flex justify-content-between align-items-start">
                        <div class="flex-grow-1">
                            <div class="d-flex align-items-center mb-2">
                                <i class="fas fa-box-open fa-lg text-warning me-2"></i>
                                <h5 class="alert-title mb-0">Alerta de Inventario Bajo</h5>
                            </div>
                            <p class="text-muted small mb-2">Productos con niveles de stock cercanos o por debajo del mínimo.</p>
                            <div class="table-responsive">
                            <div class="table-responsive">
                                <table style="width: 100%; border-collapse: separate; border-spacing: 0;">
                                    <thead>
                                        <tr style="background: #fafafa;">
                                            <th style="color: #6b7280; font-weight: 500; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; padding: 12px 16px; text-align: left; border-bottom: 1px solid #e5e7eb;">Producto</th>
                                            <th style="color: #6b7280; font-weight: 500; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; padding: 12px 16px; text-align: left; border-bottom: 1px solid #e5e7eb;">Categoría</th>
                                            <th style="color: #6b7280; font-weight: 500; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; padding: 12px 16px; text-align: center; border-bottom: 1px solid #e5e7eb;">Stock Actual</th>
                                            <th style="color: #6b7280; font-weight: 500; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; padding: 12px 16px; text-align: center; border-bottom: 1px solid #e5e7eb;">Stock Mínimo</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        ${productosHTML}
                                    </tbody>
                                </table>
                            </div>
                            </div>
                        </div>
                        <button type="button" class="btn-close ms-3 mt-1" onclick="ocultarAlertaInventario()"></button>
                    </div>
                `;
            } else {
                alertaElement.style.display = 'none';
            }
        },
        error: function (error) {
            console.error("Error al obtener inventario bajo:", error);
            document.getElementById('alertasInventarioBajo').style.display = 'none';
        }
    });
}

function ocultarAlerta() {
    document.getElementById('alertasPagosPendientes').style.display = 'none';
}

function ocultarAlertaInventario() {
    document.getElementById('alertasInventarioBajo').style.display = 'none';
}

$(document).ready(function () {
    cargarAlertasPagosPendientes();
});