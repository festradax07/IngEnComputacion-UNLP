package misservlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Ejercicio 2: toma el parámetro "nombre" del requerimiento y responde "Bienvenido nombre".
 *
 * El enunciado pide sobreescribir solo doGet(). Por eso, al cambiar saludo.html a POST (inciso b)
 * el contenedor responde 405 Method Not Allowed: la implementación por defecto de doPost()
 * de HttpServlet rechaza el pedido. Hay que sobreescribir también doPost(), y lo más simple
 * es delegar en doGet().
 */
public class Bienvenida extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nombre = request.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            nombre = "visitante";
        }

        response.setContentType("text/html;charset=UTF-8");   // siempre ANTES de getWriter()
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Saludo</title></head><body>");
        out.println("<h1>Bienvenido " + Html.escapar(nombre) + "</h1>");
        out.println("<a href='saludo.html'>Volver</a>");
        out.println("</body></html>");
    }

    /** Inciso b): necesario para que el formulario funcione con method="POST". */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
