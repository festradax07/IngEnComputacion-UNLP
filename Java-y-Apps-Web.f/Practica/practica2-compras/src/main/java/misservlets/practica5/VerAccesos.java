package misservlets.practica5;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import misservlets.practica2.Html;
import misservlets.practica5.dao.Acceso;
import misservlets.practica5.dao.FactoryDAO;

/** Extra (no lo pide el enunciado): muestra los últimos accesos registrados, para comprobar el ej. 2. */
public class VerAccesos extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Accesos</title></head><body>");
        out.println("<h1>Últimos 20 accesos</h1><table border='1'>");
        out.println("<tr><th>Fecha y hora</th><th>IP</th><th>Recurso</th><th>Navegador</th></tr>");
        for (Acceso a : FactoryDAO.getAccesoDAO().ultimos(20)) {
            out.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>%n", a.fechaHora(),
                    a.ip(), Html.escapar(a.recurso()), Html.escapar(a.navegador()));
        }
        out.println("</table></body></html>");
    }
}
