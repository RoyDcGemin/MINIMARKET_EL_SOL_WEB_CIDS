package reporte;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import dto.DetalleVentaDTO;
import dto.VentaDTO;
import web.WebUtil;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Generador de documentos PDF del sistema de ventas (OpenPDF).
 *
 * Centraliza la generacion de PDF que antes vivia dentro de
 * {@code ComprobanteServlet} y agrega la exportacion de indicadores
 * de reportes a PDF.
 *
 * <p>Responsabilidades:
 * <ul>
 *   <li>Boleta / comprobante de una venta ({@link #generarComprobante}).</li>
 *   <li>Exportacion de indicadores de ventas a PDF ({@link #generarReporteIndicadores}).</li>
 * </ul>
 */
public final class ReportePDF {

    private ReportePDF() {
    }

    /* ---------------------------------------------------------------- */
    /* 1) BOLETA / COMPROBANTE DE VENTA                                 */
    /* ---------------------------------------------------------------- */

    /**
     * Genera el comprobante de venta en PDF y lo escribe en la respuesta HTTP
     * como descarga adjunta.
     *
     * @param venta  venta con sus detalles (no nula).
     * @param resp respuesta HTTP ya configurada por el servlet llamante.
     * @throws IOException si falla la escritura del PDF.
     */
    public static void generarComprobante(VentaDTO venta, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"comprobante_venta_" + venta.getIdVenta() + ".pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);

        Paragraph cabecera = new Paragraph("MINIMARKET EL SOL\n"
                + "Av. Los Alamos 123 - Surco, Lima\n"
                + "COMPROBANTE DE VENTA N° " + venta.getIdVenta(), titulo);
        cabecera.setAlignment(Element.ALIGN_CENTER);
        doc.add(cabecera);
        doc.add(new Paragraph(" "));

        String cajero = (venta.getUsuario() != null) ? venta.getUsuario().getNombre() : "-";
        doc.add(new Paragraph("Fecha: " + venta.getFecha()
                + "    Cajero: " + cajero, normal));
        doc.add(new Paragraph("Cliente DNI: " + venta.getDniCliente()
                + "    Nombre: " + venta.getNombreCliente(), normal));
        doc.add(new Paragraph("Metodo de pago: " + venta.getMetodoPago()
                + "    Estado: " + venta.getEstado(), normal));
        doc.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{45, 15, 20, 20});
        agregarCeldaCabecera(tabla, "Producto");
        agregarCeldaCabecera(tabla, "Cant.");
        agregarCeldaCabecera(tabla, "P. Unit.");
        agregarCeldaCabecera(tabla, "Subtotal");
        for (DetalleVentaDTO d : venta.getDetalles()) {
            tabla.addCell(new Phrase(d.getProducto().getNombre(), normal));
            tabla.addCell(new Phrase(String.valueOf(d.getCantidad()), normal));
            tabla.addCell(new Phrase(WebUtil.formatearMonto(d.getProducto().getPrecio()), normal));
            tabla.addCell(new Phrase(WebUtil.formatearMonto(d.getSubtotal()), normal));
        }
        doc.add(tabla);
        doc.add(new Paragraph(" "));

        Paragraph totales = new Paragraph(
                "Descuento: " + WebUtil.formatearMonto(venta.getDescuento()) + "\n"
                        + "TOTAL: " + WebUtil.formatearMonto(venta.getTotal()), subtitulo);
        totales.setAlignment(Element.ALIGN_RIGHT);
        doc.add(totales);
        doc.add(new Paragraph(" "));

        Paragraph pie = new Paragraph("Gracias por su compra", normal);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);

        doc.close();
    }

    /* ---------------------------------------------------------------- */
    /* 2) EXPORTACION DE INDICADORES A PDF                              */
    /* ---------------------------------------------------------------- */

    /**
     * Genera el reporte de indicadores de ventas en PDF y lo escribe en la
     * respuesta HTTP como descarga adjunta.
     *
     * @param ventas              ventas filtradas (puede estar vacia).
     * @param desde               fecha inicial del filtro ("yyyy-MM-dd").
     * @param hasta               fecha final del filtro ("yyyy-MM-dd").
     * @param stats               {maximo, minimo, promedio} de los totales.
     * @param iu                  {ingresos, utilidad, unidades} del periodo.
     * @param tprv                tiempo promedio por venta en segundos.
     * @param porcErr             porcentaje de ventas con error (anuladas/corregidas).
     * @param tpv                 ticket promedio (S/).
     * @param porcOk              porcentaje de ventas correctas.
     * @param resp                respuesta HTTP ya configurada por el servlet llamante.
     * @throws IOException si falla la escritura del PDF.
     */
    public static void generarReporteIndicadores(List<VentaDTO> ventas,
                                                 String desde,
                                                 String hasta,
                                                 double[] stats,
                                                 double[] iu,
                                                 double tprv,
                                                 double porcErr,
                                                 double tpv,
                                                 double porcOk,
                                                 HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"reporte_indicadores_" + desde + "_a_" + hasta + ".pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
        Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

        Paragraph cabecera = new Paragraph("MINIMARKET EL SOL\n"
                + "REPORTE DE INDICADORES DE VENTAS\n"
                + "Periodo: " + desde + " al " + hasta, titulo);
        cabecera.setAlignment(Element.ALIGN_CENTER);
        doc.add(cabecera);
        doc.add(new Paragraph(" "));

        // Tarjetas de indicadores principales.
        PdfPTable indicadores = new PdfPTable(2);
        indicadores.setWidthPercentage(100);
        indicadores.setWidths(new float[]{50, 50});

        addFilaIndicador(indicadores, "Tiempo promedio (TPRV)", String.format("%.2f seg/venta", tprv), normal, negrita);
        addFilaIndicador(indicadores, "Ventas con error (%ERR)", String.format("%.2f%%", porcErr), normal, negrita);
        addFilaIndicador(indicadores, "Ticket promedio (TPV)", WebUtil.formatearMonto(tpv), normal, negrita);
        addFilaIndicador(indicadores, "Ventas correctas (%OK)", String.format("%.2f%%", porcOk), normal, negrita);
        doc.add(indicadores);
        doc.add(new Paragraph(" "));

        // Maximo / minimo / promedio.
        Paragraph subMaxMin = new Paragraph("Maximo, minimo y promedio", subtitulo);
        doc.add(subMaxMin);
        PdfPTable maxmin = new PdfPTable(2);
        maxmin.setWidthPercentage(100);
        maxmin.setWidths(new float[]{60, 40});
        addFilaTabla(maxmin, "Venta maxima", WebUtil.formatearMonto(stats[0]), normal, negrita);
        addFilaTabla(maxmin, "Venta minima", WebUtil.formatearMonto(stats[1]), normal, negrita);
        addFilaTabla(maxmin, "Venta promedio", WebUtil.formatearMonto(stats[2]), normal, negrita);
        doc.add(maxmin);
        doc.add(new Paragraph(" "));

        // Ingresos / utilidad / unidades.
        Paragraph subIU = new Paragraph("Ingresos, utilidad y unidades", subtitulo);
        doc.add(subIU);
        PdfPTable iuTabla = new PdfPTable(2);
        iuTabla.setWidthPercentage(100);
        iuTabla.setWidths(new float[]{60, 40});
        addFilaTabla(iuTabla, "Ingresos del periodo", WebUtil.formatearMonto(iu[0]), normal, negrita);
        addFilaTabla(iuTabla, "Utilidad del periodo", WebUtil.formatearMonto(iu[1]), normal, negrita);
        addFilaTabla(iuTabla, "Unidades vendidas", String.valueOf((int) iu[2]), normal, negrita);
        doc.add(iuTabla);
        doc.add(new Paragraph(" "));

        // Tabla de ventas del periodo.
        Paragraph subVentas = new Paragraph("Ventas del periodo (" + ventas.size() + ")", subtitulo);
        doc.add(subVentas);
        PdfPTable tablaVentas = new PdfPTable(7);
        tablaVentas.setWidthPercentage(100);
        tablaVentas.setWidths(new float[]{8, 22, 20, 18, 14, 14, 18});

        agregarCeldaCabecera(tablaVentas, "ID");
        agregarCeldaCabecera(tablaVentas, "Fecha");
        agregarCeldaCabecera(tablaVentas, "Cajero");
        agregarCeldaCabecera(tablaVentas, "Cliente");
        agregarCeldaCabecera(tablaVentas, "DNI");
        agregarCeldaCabecera(tablaVentas, "Estado");
        agregarCeldaCabecera(tablaVentas, "Total");

        double totalVigentes = 0;
        for (VentaDTO v : ventas) {
            tablaVentas.addCell(new Phrase(String.valueOf(v.getIdVenta()), normal));
            tablaVentas.addCell(new Phrase(v.getFecha() == null ? "-" : v.getFecha(), normal));
            tablaVentas.addCell(new Phrase(
                    (v.getUsuario() != null) ? v.getUsuario().getNombre() : "-", normal));
            tablaVentas.addCell(new Phrase(v.getNombreCliente() == null ? "-" : v.getNombreCliente(), normal));
            tablaVentas.addCell(new Phrase(v.getDniCliente() == null ? "-" : v.getDniCliente(), normal));
            tablaVentas.addCell(new Phrase(v.getEstado() == null ? "-" : v.getEstado(), normal));
            tablaVentas.addCell(new Phrase(WebUtil.formatearMonto(v.getTotal()), normal));
            if ("VIGENTE".equalsIgnoreCase(v.getEstado())) {
                totalVigentes += v.getTotal();
            }
        }
        doc.add(tablaVentas);
        doc.add(new Paragraph(" "));

        Paragraph totalVigentesP = new Paragraph(
                "Total (ventas vigentes): " + WebUtil.formatearMonto(totalVigentes), negrita);
        totalVigentesP.setAlignment(Element.ALIGN_RIGHT);
        doc.add(totalVigentesP);
        doc.add(new Paragraph(" "));

        Paragraph pie = new Paragraph("Generado por el sistema de ventas del Minimarket El Sol", normal);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);

        doc.close();
    }

    /* ---------------------------------------------------------------- */
    /* Helpers privados                                                 */
    /* ---------------------------------------------------------------- */

    private static void agregarCeldaCabecera(PdfPTable tabla, String texto) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        PdfPCell celda = new PdfPCell(new Phrase(texto, f));
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setGrayFill(0.85f);
        tabla.addCell(celda);
    }

    private static void addFilaIndicador(PdfPTable tabla, String etiqueta, String valor,
                                         Font normal, Font negrita) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, normal));
        celdaEtiqueta.setGrayFill(0.92f);
        tabla.addCell(celdaEtiqueta);
        PdfPCell celdaValor = new PdfPCell(new Phrase(valor, negrita));
        tabla.addCell(celdaValor);
    }

    private static void addFilaTabla(PdfPTable tabla, String etiqueta, String valor,
                                     Font normal, Font negrita) {
        tabla.addCell(new Phrase(etiqueta, normal));
        tabla.addCell(new Phrase(valor, negrita));
    }
}
