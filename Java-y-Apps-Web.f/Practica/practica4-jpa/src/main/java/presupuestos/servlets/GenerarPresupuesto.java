package presupuestos.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presupuestos.dao.FactoryDAO;
import presupuestos.dao.ItemDAO;
import presupuestos.dao.VisitanteDAO;
import presupuestos.modelo.Item;
import presupuestos.modelo.Presupuesto;

/**
 * Calcula el presupuesto con los ítems elegidos y la cantidad de asistentes, registra al
 * visitante (nombre y email) y el presupuesto en la BD, y muestra el detalle.
 */
@WebServlet("/presupuesto")
public class GenerarPresupuesto extends HttpServlet {

    private ItemDAO itemDAO;
    private VisitanteDAO visitanteDAO;

    @Override
    public void init() {
        itemDAO = FactoryDAO.getItemDAO();
        visitanteDAO = FactoryDAO.getVisitanteDAO();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String nombre = req.getParameter("nombre");
        String email = req.getParameter("email");
        int asistentes = Math.max(1, aEntero(req.getParameter("asistentes")));

        String[] seleccion = req.getParameterValues("item");      // checkboxes con el mismo name
        List<Long> ids = seleccion == null ? List.of()
                : Arrays.stream(seleccion).map(Long::valueOf).toList();
        List<Item> items = itemDAO.recuperarPorIds(ids);

        Presupuesto p = visitanteDAO.registrarPresupuesto(nombre, email, new Presupuesto(asistentes, items));

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Presupuesto</title></head><body>");
        out.println("<h1>¡Gracias " + escapar(nombre) + "!</h1>");
        out.printf("<p>Presupuesto N° %d para %d asistentes:</p>%n", p.getId(), asistentes);
        out.println("<table border='1'><tr><th>Ítem</th><th>Costo</th></tr>");
        for (Item i : items) {
            out.printf("<tr><td>%s</td><td>$%,.0f</td></tr>%n", i.getNombre(), i.costoPara(asistentes));
        }
        out.printf("<tr><th>Total estimado</th><th>$%,.0f</th></tr></table>%n", p.getTotal());
        out.println("<p><a href='formulario'>Volver al formulario</a></p></body></html>");
    }

    private static int aEntero(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException | NullPointerException e) { return 1; }
    }

    private static String escapar(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
