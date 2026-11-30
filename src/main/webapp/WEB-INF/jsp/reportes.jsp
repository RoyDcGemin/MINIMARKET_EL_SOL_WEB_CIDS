<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sol" uri="http://elsol/funciones" %>
<jsp:include page="cabecera.jsp">
    <jsp:param name="titulo" value="Reportes"/>
</jsp:include>
<%@ include file="flash.jsp" %>

<h1 class="titulo-pagina">Reportes de ventas</h1>

<!-- Filtros aplicados a todos los bloques y a cada exportacion PDF. -->
<section class="tarjeta tarjeta-filtros">
    <h2>Filtros</h2>
    <form action="${pageContext.request.contextPath}/reportes" method="get" class="formulario formulario-filtros">
        <div class="campo">
            <label for="desde">Desde</label>
            <input type="date" id="desde" name="desde" value="${desde}">
        </div>
        <div class="campo">
            <label for="hasta">Hasta</label>
            <input type="date" id="hasta" name="hasta" value="${hasta}">
        </div>
        <div class="campo">
            <label for="cajero">Cajero</label>
            <select id="cajero" name="cajero">
                <option value="0">Todos</option>
                <c:forEach var="u" items="${cajeros}">
                    <option value="${u.idusuario}" <c:if test="${u.idusuario == idCajero}">selected</c:if>>
                        <c:out value="${u.nombre}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="campo">
            <label for="producto">Producto</label>
            <select id="producto" name="producto">
                <option value="0">Todos</option>
                <c:forEach var="p" items="${productos}">
                    <option value="${p.idProducto}" <c:if test="${p.idProducto == idProducto}">selected</c:if>>
                        <c:out value="${p.nombre}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="grupo-botones">
            <button type="submit" class="btn btn-primario">Filtrar</button>
        </div>
    </form>
    <p class="ayuda-campo">
        El filtro de fechas, cajero y producto se aplica a todos los bloques de abajo y a cada exportacion PDF individual.
    </p>
</section>

<!-- ================= 1) INDICADORES (4 tarjetas arriba) ================= -->
<section class="indicadores-grid" aria-label="Indicadores">
    <div class="tarjeta tarjeta-indicador">
        <h3>Tiempo promedio (TPRV)</h3>
        <p class="valor-grande">${tprv} seg/venta</p>
    </div>
    <div class="tarjeta tarjeta-indicador">
        <h3>Errores (%ERR)</h3>
        <p class="valor-grande">${porcErr} %</p>
    </div>
    <div class="tarjeta tarjeta-indicador">
        <h3>Ticket promedio (TPV)</h3>
        <p class="valor-grande">${sol:moneda(tpv)}</p>
    </div>
    <div class="tarjeta tarjeta-indicador">
        <h3>Ventas correctas (%OK)</h3>
        <p class="valor-grande">${porcOk} %</p>
    </div>
</section>

<!-- ================= 2) RESUMEN (2 tarjetas achatadas) ================= -->
<section class="parrilla-resumen" aria-label="Resumen del periodo">
    <div class="tarjeta tarjeta-resumen">
        <div class="cabecera-bloque">
            <span class="titulo-bloque">Maximo, minimo y promedio</span>
            <a class="btn btn-secundario btn-pequeno btn-pdf"
               href="${pageContext.request.contextPath}/reportes/pdf?bloque=maxminpromedio&amp;desde=${desde}&amp;hasta=${hasta}&amp;cajero=${idCajero}&amp;producto=${idProducto}">
                Exportar a PDF
            </a>
        </div>
        <table class="tabla tabla-resumen">
            <tbody>
                <tr><td>Venta maxima</td><td class="texto-derecha monto">${sol:moneda(maxVenta)}</td></tr>
                <tr><td>Venta minima</td><td class="texto-derecha monto">${sol:moneda(minVenta)}</td></tr>
                <tr><td>Venta promedio</td><td class="texto-derecha monto">${sol:moneda(promVenta)}</td></tr>
            </tbody>
        </table>
        <p class="ayuda-campo">Calculado con MAX, MIN y AVG de SQL sobre la columna total.</p>
    </div>

    <div class="tarjeta tarjeta-resumen">
        <div class="cabecera-bloque">
            <span class="titulo-bloque">Ingresos, utilidad y unidades</span>
            <a class="btn btn-secundario btn-pequeno btn-pdf"
               href="${pageContext.request.contextPath}/reportes/pdf?bloque=ingresos&amp;desde=${desde}&amp;hasta=${hasta}&amp;cajero=${idCajero}&amp;producto=${idProducto}">
                Exportar a PDF
            </a>
        </div>
        <table class="tabla tabla-resumen">
            <tbody>
                <tr><td>Ingresos del periodo</td><td class="texto-derecha monto">${sol:moneda(ingresos)}</td></tr>
                <tr><td>Utilidad (precio - costo)</td><td class="texto-derecha monto">${sol:moneda(utilidad)}</td></tr>
                <tr><td>Unidades vendidas</td><td class="texto-derecha">${unidades}</td></tr>
            </tbody>
        </table>
        <p class="ayuda-campo">JOIN de detalle_venta + venta + producto.</p>
    </div>
</section>

<!-- ================= 3) REGISTROS ELIMINADOS ================= -->
<section class="tarjeta tarjeta-bloque">
    <div class="cabecera-bloque">
        <span class="titulo-bloque">Registros eliminados (eliminacion logica)</span>
        <a class="btn btn-secundario btn-pequeno btn-pdf"
           href="${pageContext.request.contextPath}/reportes/pdf?bloque=eliminados&amp;cajero=${idCajero}&amp;producto=${idProducto}">
            Exportar a PDF
        </a>
    </div>
    <div class="envoltorio-tabla">
        <table class="tabla">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Codigo</th>
                    <th>Nombre</th>
                    <th class="texto-derecha">Precio</th>
                    <th class="texto-derecha">Stock</th>
                    <th>Accion</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${inactivos}">
                    <tr>
                        <td>${p.idProducto}</td>
                        <td><c:out value="${p.codigo}"/></td>
                        <td><c:out value="${p.nombre}"/></td>
                        <td class="texto-derecha monto">${sol:moneda(p.precio)}</td>
                        <td class="texto-derecha">${p.stock}</td>
                        <td>
                            <form action="${pageContext.request.contextPath}/productos" method="post">
                                <input type="hidden" name="accion" value="activar">
                                <input type="hidden" name="id" value="${p.idProducto}">
                                <button type="submit" class="btn btn-secundario btn-pequeno">Reactivar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty inactivos}">
                    <tr><td colspan="6">No hay registros desactivados.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
    <p class="ayuda-campo">Estos registros NO se borraron: tienen activo = 0 (UPDATE).</p>
</section>

<!-- ================= 4) VENTAS DEL PERIODO + DETALLE ================= -->
<section class="panel-lateral panel-lateral-ancho">
    <div class="tarjeta tarjeta-bloque">
        <div class="cabecera-bloque">
            <span class="titulo-bloque">Ventas del periodo (${ventas.size()} resultados)</span>
            <a class="btn btn-secundario btn-pequeno btn-pdf"
               href="${pageContext.request.contextPath}/reportes/pdf?bloque=ventas&amp;desde=${desde}&amp;hasta=${hasta}&amp;cajero=${idCajero}&amp;producto=${idProducto}">
                Exportar a PDF
            </a>
        </div>
        <div class="envoltorio-tabla tabla-scroll">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Fecha</th>
                        <th>Cajero</th>
                        <th>Cliente</th>
                        <th>Estado</th>
                        <th class="texto-derecha">Total</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="v" items="${ventas}">
                        <tr>
                            <td>${v.idVenta}</td>
                            <td>${v.fecha}</td>
                            <td><c:out value="${v.usuario.nombre}"/></td>
                            <td><c:out value="${v.nombreCliente}"/> (${v.dniCliente})</td>
                            <td><c:out value="${v.estado}"/></td>
                            <td class="texto-derecha monto">${sol:moneda(v.total)}</td>
                            <td>
                                <div class="grupo-botones grupo-botones-compacto">
                                    <a class="btn btn-secundario btn-pequeno"
                                       href="${pageContext.request.contextPath}/reportes?ver=${v.idVenta}&desde=${desde}&hasta=${hasta}&cajero=${idCajero}&producto=${idProducto}">Ver detalle</a>
                                    <c:if test="${v.estado == 'VIGENTE'}">
                                        <form action="${pageContext.request.contextPath}/reportes" method="post"
                                              onsubmit="return confirmarEliminacion(this, 'Anular la venta N° ${v.idVenta}?')">
                                            <input type="hidden" name="accion" value="anular">
                                            <input type="hidden" name="id" value="${v.idVenta}">
                                            <button type="submit" class="btn btn-peligro btn-pequeno">Anular</button>
                                        </form>
                                    </c:if>
                                    <a class="btn btn-secundario btn-pequeno"
                                       href="${pageContext.request.contextPath}/comprobante?id=${v.idVenta}">PDF boleta</a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty ventas}">
                        <tr><td colspan="7">No hay ventas para este filtro.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="tarjeta tarjeta-bloque">
        <div class="cabecera-bloque">
            <span class="titulo-bloque">Detalle de la venta</span>
        </div>
        <c:choose>
            <c:when test="${detalle != null}">
                <p class="detalle-titulo">VENTA N° ${detalle.idVenta} · ${detalle.fecha}</p>
                <p class="detalle-dato">Cliente: <c:out value="${detalle.nombreCliente}"/> (DNI ${detalle.dniCliente})</p>
                <p class="detalle-dato">Estado: <c:out value="${detalle.estado}"/> · Pago: <c:out value="${detalle.metodoPago}"/></p>

                <div class="envoltorio-tabla">
                    <table class="tabla tabla-detalle">
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th class="texto-derecha">Cant.</th>
                                <th class="texto-derecha">Precio</th>
                                <th class="texto-derecha">Subtotal</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="d" items="${detalle.detalles}">
                                <tr>
                                    <td><c:out value="${d.producto.nombre}"/></td>
                                    <td class="texto-derecha">${d.cantidad}</td>
                                    <td class="texto-derecha monto">${sol:moneda(d.producto.precio)}</td>
                                    <td class="texto-derecha monto">${sol:moneda(d.subtotal)}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="detalle-totales">
                    <span>Descuento: <strong>${sol:moneda(detalle.descuento)}</strong></span>
                    <span class="detalle-total-final">TOTAL: ${sol:moneda(detalle.total)}</span>
                </div>

                <div class="grupo-botones">
                    <a href="${pageContext.request.contextPath}/comprobante?id=${detalle.idVenta}" class="btn btn-primario btn-pequeno">
                        Descargar PDF de la boleta
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <p class="ayuda-campo">Seleccione una venta de la lista con "Ver detalle" para ver aca sus productos, totales y descargar la boleta.</p>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<jsp:include page="pie.jsp"/>
