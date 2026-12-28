package misservlets.practica2;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * P2 - Recibe las cantidades del formulario de Productos, las guarda en la sesión y muestra la
 * factura: golosina, cantidad y precio total por fila, más el total general.
 *
 * Los datos que se muestran salen de la SESIÓN (no del request), por eso al volver con
 * "Seguir comprando" Productos muestra las cantidades elegidas.
 * P3 (ej. 2.e): el precio unitario se toma del stock del ServletContext.
 */
public class Facturar extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        @SuppressWarnings("unchecked")
        Map<String, Double> stock = (Map<String, Double>) getServletContext().getAttribute("stock");
        HttpSession sesion = request.getSession(false);
        Carrito carrito = Carrito.de(sesion);

        // Se recorren las golosinas del stock (y no los parámetros) para no aceptar nombres inventados
        for (Map.Entry<String, Double> g : stock.entrySet()) {
            String valor = request.getParameter("cant_" + g.getKey());
            if (valor != null) {
                carrito.fijarCantidad(g.getKey(), aEntero(valor), g.getValue());
            }
        }
        // Se vuelve a setear el atributo: en un cluster es lo que dispara la réplica de la sesión
        sesion.setAttribute(Carrito.ATRIBUTO, carrito);

        doGet(request, response);
    }

    /** Muestra la factura a partir de lo que hay en la sesión. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Carrito carrito = Carrito.de(request.getSession(false));
        String ctx = request.getContextPath();

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Factura</title></head><body>");
        out.println("<h1>Factura</h1>");
        if (carrito.getItems().isEmpty()) {
            out.println("<p>No compró ninguna golosina.</p>");
        } else {
            out.println("<table border='1'><tr><th>Golosina</th><th>Cantidad</th><th>Precio total</th></tr>");
            for (ItemCarrito i : carrito.getItems()) {
                out.printf("<tr><td>%s</td><td>%d</td><td>$%.2f</td></tr>%n",
                        Html.escapar(i.getNombre()), i.getCantidad(), i.getSubtotal());
            }
            out.printf("<tr><th colspan='2'>Total general</th><th>$%.2f</th></tr></table>%n", carrito.getTotal());
        }
        out.println("<p><a href='" + response.encodeURL(ctx + "/productos") + "'>Seguir comprando</a> | ");
        out.println("<a href='" + response.encodeURL(ctx + "/terminarSesion") + "'>Salir</a></p>");
        out.println("</body></html>");
    }

    private static int aEntero(String s) {
        try {
            return Math.max(0, Integer.parseInt(s.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
