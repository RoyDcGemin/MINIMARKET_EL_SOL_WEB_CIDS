package reporte;

import com.lowagie.text.Chunk;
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
import modelo.Producto;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import web.WebUtil;

/**
 * Generador de documentos PDF del sistema de ventas (OpenPDF).
 *
 * Centraliza toda la generacion de PDF del modulo de reportes y comprobantes,
 * con un estilo profesional y coherente: encabezado de marca, tablas con
 * encabezado oscuro, filas zebra, totales resaltados y formato de moneda.
 */
public final class ReportePDF {

    private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 17);
    private static final Font F_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font F_NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9);
    private static final Font F_NORMAL_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font F_CELDA = FontFactory.getFont(FontFactory.HELVETICA, 8.5f);
    private static final Font F_CELDA_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f);
    private static final Font F_PIE = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7.5f);

    private static final float CABECERA_GRAY = 0.20f;   /* azul oscuro de la marca en tablas */
    private static final float FILA_ZEBRA = 0.95f;

    private ReportePDF() {
    }

    /* ==================================================================== */
    /*  Helpers de pagina                                                   */
    /* ==================================================================== */

    /** Escribe el encabezado de marca (barra azul + titulo del reporte). */
    private static void escribirEncabezado(Document doc, String tituloReporte, String subtitulo)
            throws IOException {
        Paragraph marca = new Paragraph("MINIMARKET EL SOL", F_TITULO);
        marca.setAlignment(Element.ALIGN_CENTER);
        marca.setSpacingAfter(2);
        doc.add(marca);

        Paragraph lema = new Paragraph("Av. Los Alamos 123 - Surco, Lima  ·  Sistema de Ventas", F_NORMAL);
        lema.setAlignment(Element.ALIGN_CENTER);
        lema.setSpacingAfter(6);
        doc.add(lema);

        if (tituloReporte != null && !tituloReporte.isBlank()) {
            Paragraph titulo = new Paragraph(tituloReporte, F_SUBTITULO);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(2);
            doc.add(titulo);
        }
        if (subtitulo != null && !subtitulo.isBlank()) {
            Paragraph sub = new Paragraph(subtitulo, F_NORMAL);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(8);
            doc.add(sub);
        }

        // Linea separadora grafica (tabla de una celda con fondo azul).
        PdfPTable barra = new PdfPTable(1);
        barra.setWidthPercentage(100);
        PdfPCell celdaBarra = new PdfPCell(new Phrase(" "));
        celdaBarra.setBackgroundColor(new java.awt.Color(31, 78, 121));
        celdaBarra.setFixedHeight(4);
        celdaBarra.setBorder(0);
        barra.addCell(celdaBarra);
        doc.add(barra);
        doc.add(new Paragraph(" "));
    }

    /** Escribe el pie de pagina con fecha de generacion. */
    private static void escribirPie(Document doc) throws IOException {
        doc.add(new Paragraph(" "));
        String generado = "Generado el " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        Paragraph pie = new Paragraph(generado + "  ·  Minimarket El Sol - Sistema de Ventas", F_PIE);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);
    }

    /** Crea una celda de encabezado de tabla (fondo azul, texto blanco, centrada). */
    private static PdfPCell celdaCabecera(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_CELDA_BOLD));
        c.setBackgroundColor(new java.awt.Color(31, 78, 121));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setPadding(4);
        return c;
    }

    /** Crea una celda normal de tabla. */
    private static PdfPCell celda(String texto, boolean alinearDerecha) {
        PdfPCell c = new PdfPCell(new Phrase(texto == null ? "-" : texto, F_CELDA));
        c.setHorizontalAlignment(alinearDerecha ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setPadding(3);
        return c;
    }

    /** Crea una celda con valor resaltado (negrita). */
    private static PdfPCell celdaValor(String texto, boolean alinearDerecha) {
        PdfPCell c = new PdfPCell(new Phrase(texto == null ? "-" : texto, F_CELDA_BOLD));
        c.setHorizontalAlignment(alinearDerecha ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setPadding(3);
        return c;
    }

    /** Devuelve el color de fondo de una fila segun su indice (zebra). */
    private static java.awt.Color colorFila(int indice) {
        return (indice % 2 == 0) ? java.awt.Color.WHITE : new java.awt.Color(240, 244, 248);
    }

    /* ==================================================================== */
    /*  1) BOLETA / COMPROBANTE DE VENTA                                    */
    /* ==================================================================== */

    /**
     * Genera el comprobante de venta en PDF y lo escribe en la respuesta HTTP
     * como descarga adjunta.
     */
    public static void generarComprobante(VentaDTO venta, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"comprobante_venta_" + venta.getIdVenta() + ".pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "COMPROBANTE DE VENTA N° " + venta.getIdVenta(), null);

        String cajero = (venta.getUsuario() != null) ? venta.getUsuario().getNombre() : "-";
        doc.add(new Paragraph("Fecha: " + venta.getFecha()
                + "      Cajero: " + cajero, F_NORMAL));
        doc.add(new Paragraph("Cliente DNI: " + venta.getDniCliente()
                + "      Nombre: " + venta.getNombreCliente(), F_NORMAL));
        doc.add(new Paragraph("Metodo de pago: " + venta.getMetodoPago()
                + "      Estado: " + venta.getEstado(), F_NORMAL));
        doc.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{45, 12, 20, 23});
        tabla.addCell(celdaCabecera("Producto"));
        tabla.addCell(celdaCabecera("Cant."));
        tabla.addCell(celdaCabecera("P. Unit."));
        tabla.addCell(celdaCabecera("Subtotal"));

        int i = 0;
        for (DetalleVentaDTO d : venta.getDetalles()) {
            java.awt.Color bg = colorFila(i++);
            PdfPCell c1 = celda(d.getProducto().getNombre(), false);
            c1.setBackgroundColor(bg);
            tabla.addCell(c1);
            PdfPCell c2 = celda(String.valueOf(d.getCantidad()), true);
            c2.setBackgroundColor(bg);
            tabla.addCell(c2);
            PdfPCell c3 = celda(WebUtil.formatearMonto(d.getProducto().getPrecio()), true);
            c3.setBackgroundColor(bg);
            tabla.addCell(c3);
            PdfPCell c4 = celda(WebUtil.formatearMonto(d.getSubtotal()), true);
            c4.setBackgroundColor(bg);
            tabla.addCell(c4);
        }
        doc.add(tabla);
        doc.add(new Paragraph(" "));

        PdfPTable totales = new PdfPTable(2);
        totales.setWidthPercentage(100);
        totales.setWidths(new float[]{80, 20});
        PdfPCell t1 = new PdfPCell(new Phrase("Descuento:", F_NORMAL));
        t1.setPadding(3);
        t1.setBorder(0);
        totales.addCell(t1);
        PdfPCell t2 = celdaValor(WebUtil.formatearMonto(venta.getDescuento()), true);
        t2.setBorder(0);
        totales.addCell(t2);

        PdfPCell t3 = new PdfPCell(new Phrase("TOTAL:", F_NORMAL_BOLD));
        t3.setPadding(3);
        t3.setBorder(0);
        totales.addCell(t3);
        PdfPCell t4 = celdaValor(WebUtil.formatearMonto(venta.getTotal()), true);
        t4.setBorder(0);
        totales.addCell(t4);
        doc.add(totales);
        doc.add(new Paragraph(" "));

        Paragraph gracias = new Paragraph("Gracias por su compra", F_NORMAL);
        gracias.setAlignment(Element.ALIGN_CENTER);
        doc.add(gracias);

        escribirPie(doc);
        doc.close();
    }

    /* ==================================================================== */
    /*  2) EXPORTACIONES POR BLOQUE                                         */
    /* ==================================================================== */

    /** Exporta los 4 indicadores principales (TPRV, %ERR, TPV, %OK). */
    public static void generarIndicadores(double tprv, double porcErr, double tpv, double porcOk,
                                          HttpServletResponse resp) throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"indicadores.pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "INDICADORES DE VENTAS", null);

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{50, 50});

        addFilaIndicador(tabla, "Tiempo promedio (TPRV)", String.format("%.2f seg/venta", tprv));
        addFilaIndicador(tabla, "Ventas con error (%ERR)", String.format("%.2f%%", porcErr));
        addFilaIndicador(tabla, "Ticket promedio (TPV)", WebUtil.formatearMonto(tpv));
        addFilaIndicador(tabla, "Ventas correctas (%OK)", String.format("%.2f%%", porcOk));

        doc.add(tabla);
        escribirPie(doc);
        doc.close();
    }

    /** Exporta maximo, minimo y promedio de los totales. */
    public static void generarMaxMinPromedio(double[] stats, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"maximo_minimo_promedio.pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "MAXIMO, MINIMO Y PROMEDIO", null);

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{60, 40});
        tabla.addCell(celdaCabecara("Concepto"));
        tabla.addCell(celdaCabecara("Valor"));

        addFilaValor(tabla, "Venta maxima", WebUtil.formatearMonto(stats[0]));
        addFilaValor(tabla, "Venta minima", WebUtil.formatearMonto(stats[1]));
        addFilaValor(tabla, "Venta promedio", WebUtil.formatearMonto(stats[2]));

        doc.add(tabla);
        escribirPie(doc);
        doc.close();
    }

    /** Exporta registros eliminados (productos inactivos, logica). */
    public static void generarEliminados(List<Producto> inactivos, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"registros_eliminados.pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "REGISTROS ELIMINADOS (ELIMINACION LOGICA)", null);

        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{8, 14, 26, 14, 12, 20});
        tabla.addCell(celdaCabecera("ID"));
        tabla.addCell(celdaCabecera("Codigo"));
        tabla.addCell(celdaCabecera("Nombre"));
        tabla.addCell(celdaCabecara("Precio"));
        tabla.addCell(celdaCabecara("Stock"));
        tabla.addCell(celdaCabecara("Estado"));

        int i = 0;
        for (Producto p : inactivos) {
            java.awt.Color bg = colorFila(i++);
            PdfPCell c1 = celda(String.valueOf(p.getIdProducto()), true);
            c1.setBackgroundColor(bg);
            tabla.addCell(c1);
            PdfPCell c2 = celda(p.getCodigo(), false);
            c2.setBackgroundColor(bg);
            tabla.addCell(c2);
            PdfPCell c3 = celda(p.getNombre(), false);
            c3.setBackgroundColor(bg);
            tabla.addCell(c3);
            PdfPCell c4 = celda(WebUtil.formatearMonto(p.getPrecio()), true);
            c4.setBackgroundColor(bg);
            tabla.addCell(c4);
            PdfPCell c5 = celda(String.valueOf(p.getStock()), true);
            c5.setBackgroundColor(bg);
            tabla.addCell(c5);
            PdfPCell c6 = celda("Inactivo (activo = 0)", false);
            c6.setBackgroundColor(bg);
            tabla.addCell(c6);
        }
        doc.add(tabla);
        doc.add(new Paragraph(" "));
        Paragraph nota = new Paragraph(
                "Estos registros NO se borraron: tienen activo = 0 (UPDATE). Pueden reactivarse desde Productos.",
                F_NORMAL);
        nota.setSpacingBefore(6);
        doc.add(nota);

        escribirPie(doc);
        doc.close();
    }

    /** Exporta ingresos, utilidad y unidades del periodo. */
    public static void generarIngresos(double[] iu, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"ingresos_utilidad_stock.pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "INGRESOS, UTILIDAD Y UNIDADES", null);

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{60, 40});
        tabla.addCell(celdaCabecara("Concepto"));
        tabla.addCell(celdaCabecara("Valor"));

        addFilaValor(tabla, "Ingresos del periodo", WebUtil.formatearMonto(iu[0]));
        addFilaValor(tabla, "Utilidad (precio - costo)", WebUtil.formatearMonto(iu[1]));
        addFilaValor(tabla, "Unidades vendidas", String.valueOf((int) iu[2]));

        doc.add(tabla);
        escribirPie(doc);
        doc.close();
    }

    /** Exporta el listado de ventas del periodo con sus totales. */
    public static void generarVentas(List<VentaDTO> ventas, String desde, String hasta,
                                     HttpServletResponse resp) throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"ventas_" + desde + "_a_" + hasta + ".pdf\"");

        Document doc = new Document();
        PdfWriter.getInstance(doc, resp.getOutputStream());
        doc.open();

        escribirEncabezado(doc, "VENTAS DEL PERIODO", "Desde " + desde + " hasta " + hasta);

        PdfPTable tabla = new PdfPTable(7);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{8, 20, 18, 20, 12, 12, 20});
        tabla.addCell(celdaCabecera("ID"));
        tabla.addCell(celdaCabecara("Fecha"));
        tabla.addCell(celdaCabecara("Cajero"));
        tabla.addCell(celdaCabecara("Cliente"));
        tabla.addCell(celdaCabecara("DNI"));
        tabla.addCell(celdaCabecara("Estado"));
        tabla.addCell(celdaCabecara("Total"));

        double totalVigentes = 0;
        int i = 0;
        for (VentaDTO v : ventas) {
            java.awt.Color bg = colorFila(i++);
            PdfPCell c1 = celda(String.valueOf(v.getIdVenta()), true);
            c1.setBackgroundColor(bg);
            tabla.addCell(c1);
            PdfPCell c2 = celda(v.getFecha() == null ? "-" : v.getFecha(), false);
            c2.setBackgroundColor(bg);
            tabla.addCell(c2);
            PdfPCell c3 = celda((v.getUsuario() != null) ? v.getUsuario().getNombre() : "-", false);
            c3.setBackgroundColor(bg);
            tabla.addCell(c3);
            PdfPCell c4 = celda(v.getNombreCliente() == null ? "-" : v.getNombreCliente(), false);
            c4.setBackgroundColor(bg);
            tabla.addCell(c4);
            PdfPCell c5 = celda(v.getDniCliente() == null ? "-" : v.getDniCliente(), true);
            c5.setBackgroundColor(bg);
            tabla.addCell(c5);
            PdfPCell c6 = celda(v.getEstado() == null ? "-" : v.getEstado(), false);
            c6.setBackgroundColor(bg);
            tabla.addCell(c6);
            PdfPCell c7 = celda(WebUtil.formatearMonto(v.getTotal()), true);
            c7.setBackgroundColor(bg);
            tabla.addCell(c7);
            if ("VIGENTE".equalsIgnoreCase(v.getEstado())) {
                totalVigentes += v.getTotal();
            }
        }
        doc.add(tabla);
        doc.add(new Paragraph(" "));

        PdfPTable totalTabla = new PdfPTable(2);
        totalTabla.setWidthPercentage(100);
        totalTabla.setWidths(new float[]{80, 20});
        PdfPCell lt1 = new PdfPCell(new Phrase("Total (ventas vigentes):", F_NORMAL_BOLD));
        lt1.setPadding(3);
        lt1.setBorder(0);
        lt1.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalTabla.addCell(lt1);
        PdfPCell lt2 = celdaValor(WebUtil.formatearMonto(totalVigentes), true);
        lt2.setBorder(0);
        totalTabla.addCell(lt2);
        doc.add(totalTabla);

        escribirPie(doc);
        doc.close();
    }

    /* ==================================================================== */
    /*  Helpers privados                                                    */
    /* ==================================================================== */

    private static void addFilaIndicador(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, F_NORMAL));
        celdaEtiqueta.setBackgroundColor(new java.awt.Color(240, 244, 248));
        celdaEtiqueta.setPadding(5);
        tabla.addCell(celdaEtiqueta);
        PdfPCell celdaValor = new PdfPCell(new Phrase(valor, F_NORMAL_BOLD));
        celdaValor.setPadding(5);
        tabla.addCell(celdaValor);
    }

    private static void addFilaValor(PdfPTable tabla, String etiqueta, String valor) {
        tabla.addCell(new Phrase(etiqueta, F_CELDA));
        tabla.addCell(new Phrase(valor, F_CELDA_BOLD));
    }

    private static PdfPCell celdaCabecara(String texto) {
        return celdaCabecera(texto);
    }
}
