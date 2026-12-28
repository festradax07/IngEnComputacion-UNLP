package misservlets.practica3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * P3 ej. 2.c - Listener de contexto que carga el stock de golosinas en memoria al arrancar la app.
 *
 * contextInitialized() se ejecuta UNA vez, antes de que la aplicación atienda cualquier pedido.
 * Lee la ruta del archivo del parámetro de contexto "stock" (<context-param> del web.xml),
 * lo abre con getResourceAsStream (funciona aunque la app esté dentro de un .war) y deja el
 * resultado como atributo de alcance APLICACIÓN: todos los servlets lo obtienen con
 * getServletContext().getAttribute("stock").
 *
 * Se declara con <listener> en el web.xml (es lo que agrega el asistente del IDE);
 * con anotaciones sería @WebListener.
 */
public class InicializaStock implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        String ruta = contexto.getInitParameter("stock");   // "/WEB-INF/recursos/stock.txt"

        Map<String, Double> stock = new LinkedHashMap<>();
        try (InputStream is = contexto.getResourceAsStream(ruta)) {
            if (is == null) {
                contexto.log("No se encontró el archivo de stock: " + ruta);
            } else {
                BufferedReader lector = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                String linea;
                while ((linea = lector.readLine()) != null) {
                    int coma = linea.lastIndexOf(',');
                    if (linea.isBlank() || coma < 0) continue;
                    String nombre = linea.substring(0, coma).trim();
                    double precio = Double.parseDouble(linea.substring(coma + 1).trim());
                    stock.put(nombre, precio);
                }
            }
        } catch (IOException | NumberFormatException e) {
            contexto.log("Error leyendo el stock", e);
        }

        // Solo lectura: lo usan muchos threads a la vez, así nadie puede modificarlo
        contexto.setAttribute("stock", Collections.unmodifiableMap(stock));
        contexto.log("Stock cargado: " + stock.size() + " golosinas");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        evento.getServletContext().removeAttribute("stock");
    }
}
