package misservlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Ejercicio 3: cuenta las visitas SIN variables de clase (static).
 *
 * Funciona con una variable de INSTANCIA porque el contenedor crea una única instancia del
 * servlet (singleton) y la reutiliza para todos los requerimientos, de todos los navegadores.
 * Por eso el contador es compartido: no es "por usuario".
 *
 * Como service() se ejecuta en varios threads a la vez, visitas++ no es atómico
 * (leer, sumar, escribir) y dos pedidos simultáneos podrían perder una visita.
 * Por eso el incremento va en un bloque synchronized.
 */
public class ContadorVisitas extends HttpServlet {

    private int visitas;   // variable de instancia, compartida por todos los threads

    @Override
    public void init() throws ServletException {
        visitas = 0;       // se ejecuta una sola vez, al cargar el servlet
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int actual;
        synchronized (this) {
            visitas++;
            actual = visitas;
        }

        // Evita que el navegador muestre una copia cacheada (la "nota" del enunciado)
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Contador</title></head><body>");
        out.println("<h1>Este servlet lo visitaron: " + actual + " usuario/s</h1>");
        out.println("</body></html>");
    }
}
