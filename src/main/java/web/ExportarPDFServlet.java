package web;

import controller.VentaController;
import dto.VentaDTO;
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
 * Exporta el REPORTE DE INDICADORES a PDF (.pdf) usando OpenPDF.
 *
 * Ruta: {@code /reportes/pdf?desde=aaaa-mm-dd&hasta=aaaa-mm-dd&cajero=N&producto=N}
 *
 * Es el complemento PDF de {@link ExportarExcelServlet}: misma logica de
 * filtros e indicadores, salida en PDF en lugar de Excel. Solo accesible
 * para el perfil ADMIN (lo controla AuthFilter).
 */
@WebServlet(name = "ExportarPDFServlet", urlPatterns = {"/reportes/pdf"})
public class ExportarPDFServlet extends HttpServlet {

    private final VentaController ventaController = new VentaController();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String desde = valor(req.getParameter("desde"), LocalDate.now().minusDays(30).toString());
        String hasta = valor(req.getParameter("hasta"), LocalDate.now().toString());
        int idCajero = entero(req.getParameter("cajero"));
        int idProducto = entero(req.getParameter("producto"));

        ArrayList<VentaDTO> ventas = ventaController.listarConFiltros(desde, hasta, idCajero, idProducto);

        // Indicadores (misma logica que ReportesServlet).
        double tprv = tiempoPromedio(ventas);
        double porcErr = porcentajeErrores(ventas);
        double tpv = ticketPromedio(ventas);
        double porcOk = porcentajeCorrectas(ventas);

        double[] stats = ventaController.maxMinPromedio(desde, hasta);
        double[] iu = ventaController.ingresosUtilidad(desde, hasta);

        // OpenPDF: genera el PDF y lo escribe directo en la respuesta.
        ReportePDF.generarReporteIndicadores(ventas, desde, hasta, stats, iu,
                tprv, porcErr, tpv, porcOk, resp);
    }

    /** Devuelve el valor o un valor por defecto si viene vacio. */
    private String valor(String v, String porDefecto) {
        return (v == null || v.isBlank()) ? porDefecto : v.trim();
    }

    /** Convierte un parametro a int (0 si falta o no es numero). */
    private int entero(String v) {
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** TPRV (seg) = promedio de (hora_fin - hora_inicio) sobre las ventas
     *  que tienen ambas marcas. */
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

    /** %ERR = (anuladas + corregidas) / total * 100. */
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

    /** TPV (S/) = suma de totales / numero de ventas. */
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

    /** %OK = ventas completas (con detalle) / total * 100. */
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

    /** Segundos entre dos marcas "yyyy-MM-dd HH:mm:ss" (null si no parsean). */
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
