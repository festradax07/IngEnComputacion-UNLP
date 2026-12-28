package presupuestos.servlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import presupuestos.dao.FactoryDAO;
import presupuestos.dao.ItemDAO;
import presupuestos.modelo.Item;

/** Arma el formulario con los ítems y precios que recupera de la BD (vía DAO). */
@WebServlet("/formulario")
public class GenerarFormulario extends HttpServlet {

    private ItemDAO itemDAO;

    @Override
    public void init() {
        itemDAO = FactoryDAO.getItemDAO();   // el servlet no sabe que es JPA
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Presupuesto</title></head><body>");
        out.println("<h1>Presupuesto de casamiento</h1>");
        out.println("<form method='post' action='presupuesto'>");
        out.println("<p>Cantidad de asistentes: <input type='number' name='asistentes' min='1' value='100' required></p>");
        out.println("<table border='1'><tr><th></th><th>Ítem</th><th>Precio</th></tr>");
        for (Item i : itemDAO.recuperarTodos("id")) {
            out.printf("<tr><td><input type='checkbox' name='item' value='%d'></td><td>%s</td><td>$%,.0f%s</td></tr>%n",
                    i.getId(), i.getNombre(), i.getPrecio(), i.isPorPersona() ? " c/u" : "");
        }
        out.println("</table>");
        out.println("<p>Nombre: <input type='text' name='nombre' required></p>");
        out.println("<p>Email: <input type='email' name='email' required></p>");
        out.println("<input type='submit' value='Calcular presupuesto'></form>");
        out.println("</body></html>");
    }
}
