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
 * P2 - Arma el formulario con las golosinas (nombre, precio, cantidad a comprar).
 *
 * Versión P2 original: el stock se leía de los <init-param> en init().
 * Versión P3 (ej. 2.d, la actual): no hay init(); el stock lo carga el listener InicializaStock
 * y se lo pide al ServletContext con getAttribute("stock").
 *
 * Las cantidades se muestran actualizadas con lo que el usuario ya tiene en la sesión.
 * El control de "¿está logueado?" lo hace el filtro FiltroControlaSesion (P5).
 */
public class Productos extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        @SuppressWarnings("unchecked")
        Map<String, Double> stock = (Map<String, Double>) getServletContext().getAttribute("stock");
        HttpSession sesion = request.getSession(false);
        Carrito carrito = Carrito.de(sesion);
        String ctx = request.getContextPath();

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Golosinas</title></head><body>");
        out.println("<h1>Golosinas</h1>");
        out.println("<p>Hola " + Html.escapar((String) sesion.getAttribute("apellidoNombres")) + "</p>");

        // encodeURL: si el navegador no acepta cookies, agrega ;jsessionid=... a la URL (P2 ej. 2)
        out.println("<form method='post' action='" + response.encodeURL(ctx + "/facturar") + "'>");
        out.println("<table border='1'><tr><th>Golosina</th><th>Precio unitario</th><th>Cantidad</th></tr>");
        for (Map.Entry<String, Double> g : stock.entrySet()) {
            String nombre = Html.escapar(g.getKey());
            out.printf("<tr><td>%s</td><td>$%.2f</td>"
                     + "<td><input type='number' min='0' name='cant_%s' value='%d'></td></tr>%n",
                    nombre, g.getValue(), nombre, carrito.cantidadDe(g.getKey()));
        }
        out.println("</table><br><input type='submit' value='Comprar'></form>");
        out.println("<p><a href='" + response.encodeURL(ctx + "/terminarSesion") + "'>Salir</a></p>");
        out.println("</body></html>");
    }
}
