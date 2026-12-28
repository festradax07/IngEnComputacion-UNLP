package misservlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * P3 ej. 1 - Responde "Bienvenida" + nombre.
 * Cuando llega por forward(), el método HTTP sigue siendo el del pedido original (POST),
 * por eso se atienden los dos.
 */
@WebServlet("/holaservlet")
public class HolaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) nombre = "visitante";

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Hola</title></head><body>");
        out.println("<h1>Bienvenida " + nombre.replace("<", "&lt;").replace(">", "&gt;") + "</h1>");
        out.println("<p>URI pedida por el navegador: " + request.getAttribute("jakarta.servlet.forward.request_uri") + "</p>");
        out.println("<p>Servlet que respondió: " + request.getServletPath() + "</p>");
        out.println("<a href='inicio.html'>Volver</a></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
