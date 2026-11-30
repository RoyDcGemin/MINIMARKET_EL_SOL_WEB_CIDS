package web;

import controller.ProductoController;
import controller.VentaController;
import dto.VentaDTO;
import modelo.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import reporte.ReportePDF;

/**
 * Exporta cada bloque de reportes a PDF (.pdf) usando OpenPDF.
 *
 * Ruta: {@code /reportes/pdf?bloque=<indicadores|maxminpromedio|eliminados|ingresos|ventas>
 *                    &desde=aaaa-mm-dd&hasta=aaaa-mm-dd&cajero=N&producto=N}
 *
 * El filtro de fechas (desde/hasta, cajero, producto) se aplica a todos los
 * bloques que lo admiten. Cada bloque tiene su propio archivo de salida.
 * Solo accesible para el perfil ADMIN (lo controla AuthFilter).
 */
@WebServlet(name = "ExportarPDFServlet", urlPatterns = {"/reportes/pdf"})
public class ExportarPDFServlet extends HttpServlet {

    private final VentaController ventaController = new VentaController();
    private final ProductoController productoController = new ProductoController();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String bloque = valor(req.getParameter("bloque"), "ventas");
        String desde = valor(req.getParameter("desde"), LocalDate.now().minusDays(30).toString());
        String hasta = valor(req.getParameter("hasta"), LocalDate.now().toString());
        int idCajero = entero(req.getParameter("cajero"));
        int idProducto = entero(req.getParameter("producto"));

        switch (bloque) {
            case "indicadores" -> exportarIndicadores(desde, hasta, idCajero, idProducto, resp);
            case "maxminpromedio" -> exportarMaxMinPromedio(desde, hasta, resp);
            case "eliminados" -> exportarEliminados(resp);
            case "ingresos" -> exportarIngresos(desde, hasta, resp);
            case "ventas" -> exportarVentas(desde, hasta, idCajero, idProducto, resp);
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Bloque de reporte no valido: " + bloque);
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Exportadores por bloque                                           */
    /* ------------------------------------------------------------------ */

    private void exportarIndicadores(String desde, String hasta, int idCajero, int idProducto,
                                     HttpServletResponse resp) throws IOException {
        ArrayList<VentaDTO> ventas = ventaController.listarConFiltros(desde, hasta, idCajero, idProducto);
        double tprv = tiempoPromedio(ventas);
        double porcErr = porcentajeErrores(ventas);
        double tpv = ticketPromedio(ventas);
        double porcOk = porcentajeCorrectas(ventas);
        ReportePDF.generarIndicadores(tprv, porcErr, tpv, porcOk, resp);
    }

    private void exportarMaxMinPromedio(String desde, String hasta, HttpServletResponse resp)
            throws IOException {
        double[] stats = ventaController.maxMinPromedio(desde, hasta);
        ReportePDF.generarMaxMinPromedio(stats, resp);
    }

    private void exportarEliminados(HttpServletResponse resp) throws IOException {
        ArrayList<Producto> inactivos = productoController.listarInactivos();
        ReportePDF.generarEliminados(inactivos, resp);
    }

    private void exportarIngresos(String desde, String hasta, HttpServletResponse resp)
            throws IOException {
        double[] iu = ventaController.ingresosUtilidad(desde, hasta);
        ReportePDF.generarIngresos(iu, resp);
    }

    private void exportarVentas(String desde, String hasta, int idCajero, int idProducto,
                                HttpServletResponse resp) throws IOException {
        ArrayList<VentaDTO> ventas = ventaController.listarConFiltros(desde, hasta, idCajero, idProducto);
        ReportePDF.generarVentas(ventas, desde, hasta, resp);
    }

    /* ------------------------------------------------------------------ */
    /*  Utilidades                                                        */
    /* ------------------------------------------------------------------ */

    private String valor(String v, String porDefecto) {
        return (v == null || v.isBlank()) ? porDefecto : v.trim();
    }

    private int entero(String v) {
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private double tiempoPromedio(ArrayList<VentaDTO> ventas) {
        long suma = 0;
        int n = 0;
        for (VentaDTO v : ventas) {
            Long segundos = segundosEntre(v.getHoraInicio(), v.getHoraFin());
            if (segundos != null && segundos >= 0) {
                suma += segundos;
                n++;
            }
        }
        return (n == 0) ? 0 : ((double) suma) / n;
    }

    private double porcentajeErrores(ArrayList<VentaDTO> ventas) {
        if (ventas.isEmpty()) {
            return 0;
        }
        int malas = 0;
        for (VentaDTO v : ventas) {
            if (!"VIGENTE".equalsIgnoreCase(v.getEstado())) {
                malas++;
            }
        }
        return (malas * 100.0) / ventas.size();
    }

    private double ticketPromedio(ArrayList<VentaDTO> ventas) {
        if (ventas.isEmpty()) {
            return 0;
        }
        double suma = 0;
        for (VentaDTO v : ventas) {
            suma += v.getTotal();
        }
        return suma / ventas.size();
    }

    private double porcentajeCorrectas(ArrayList<VentaDTO> ventas) {
        if (ventas.isEmpty()) {
            return 0;
        }
        int buenas = 0;
        for (VentaDTO v : ventas) {
            if (v.getDetalles() != null && !v.getDetalles().isEmpty()
                    && "VIGENTE".equalsIgnoreCase(v.getEstado())) {
                buenas++;
            }
        }
        return (buenas * 100.0) / ventas.size();
    }

    private Long segundosEntre(String inicio, String fin) {
        try {
            java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            java.time.LocalDateTime a = java.time.LocalDateTime.parse(inicio, f);
            java.time.LocalDateTime b = java.time.LocalDateTime.parse(fin, f);
            return java.time.temporal.ChronoUnit.SECONDS.between(a, b);
        } catch (Exception ex) {
            return null;
        }
    }
}
