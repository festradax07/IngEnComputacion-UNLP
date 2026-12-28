package misservlets;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * P3 ej. 1 - Lee la opción elegida en inicio.html y decide a qué recurso invocar.
 * Cada caso usa un mecanismo distinto (ver README):
 *
 *  hola       -> forward() del RequestDispatcher (mismo contexto, del lado del servidor)
 *  productos  -> sendRedirect() a otro contexto del mismo servidor (/compras/productos)
 *  productosX -> extra: forward() a OTRO contexto (acceso cross-context)
 *  google     -> sendRedirect() a otro servidor (URL absoluta)
 *  otro       -> vuelve a inicio.html
 */
@WebServlet("/controla")
public class Controla extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String destino = request.getParameter("destino");
        if (destino == null) destino = "";

        switch (destino) {
            case "hola" -> {
                // forward: el servidor pasa ESTE MISMO request/response a /holaservlet.
                // El navegador no se entera (la URL sigue siendo /pruebas/controla) y el
                // parámetro "nombre" sigue disponible en el request.
                RequestDispatcher rd = request.getRequestDispatcher("/holaservlet");
                rd.forward(request, response);
            }
            case "productos" ->
                // Otro contexto (otra aplicación web). forward no puede salir del contexto propio
                // sin cross-context, así que se le pide al NAVEGADOR que vaya (302 + Location).
                response.sendRedirect("/compras/productos");
            case "productosCrossContext" -> {
                // Acceso cross-context: obtener el ServletContext de OTRA app del mismo servidor.
                // Tomcat devuelve null salvo que esta app tenga crossContext="true" (META-INF/context.xml).
                ServletContext compras = getServletContext().getContext("/compras");
                if (compras == null) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "crossContext deshabilitado");
                    return;
                }
                compras.getRequestDispatcher("/productos").forward(request, response);
            }
            case "google" ->
                // Otro servidor: la única opción del lado del servidor es redirigir al navegador.
                response.sendRedirect("https://www.google.com.ar/search?q="
                        + URLEncoder.encode(nombre(request), StandardCharsets.UTF_8));
            default ->
                response.sendRedirect(request.getContextPath() + "/inicio.html");
        }
    }

    private static String nombre(HttpServletRequest request) {
        String n = request.getParameter("nombre");
        return n == null ? "" : n;
    }
}
