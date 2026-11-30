package web;

import controller.VentaController;
import dto.VentaDTO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import reporte.ReportePDF;

/**
 * Descarga del COMPROBANTE como archivo PDF (/comprobante?id=N).
 *
 * Reemplaza al TXT del proyecto base: el PDF se genera al vuelo con
 * OpenPDF y se envia como descarga, con formato (cabecera de la
 * minimarket, detalle, totales y pie).
 *
 * La generacion del PDF esta delegada en {@link ReportePDF}.
 */
@WebServlet(name = "ComprobanteServlet", urlPatterns = {"/comprobante"})
public class ComprobanteServlet extends HttpServlet {

    private final VentaController ventaController = new VentaController();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int idVenta;
        try {
            idVenta = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id de venta no valido");
            return;
        }

        VentaDTO venta = null;
        for (VentaDTO v : ventaController.listarVentasConDetalles()) {
            if (v.getIdVenta() == idVenta) {
                venta = v;
                break;
            }
        }

        if (venta == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Venta no encontrada");
            return;
        }

        // Delegacion: ReportePDF se encarga de generar el comprobante.
        ReportePDF.generarComprobante(venta, resp);
    }
}
