package misservlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Ejercicio 5: encuesta de mascotas.
 *
 * Todos los checkbox se llaman "mascotas", así que el navegador manda el parámetro repetido:
 *   mascotas=perro&mascotas=gato
 * getParameter("mascotas") devolvería solo el primero; hay que usar getParameterValues().
 *
 * Inciso b): con un <select name="mascotas" multiple> el navegador manda exactamente el
 * mismo formato, así que el servlet NO necesita cambios.
 *
 * Los totales son estado compartido entre todos los usuarios (una instancia por servlet),
 * por eso se modifican dentro de bloques synchronized.
 */
public class Encuesta extends HttpServlet {

    private final Map<String, Integer> votos = new LinkedHashMap<>();

    @Override
    public void init() throws ServletException {
        for (String m : new String[] {"perro", "gato", "hamster", "tortuga", "conejo", "pez"}) {
            votos.put(m, 0);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String[] elegidas = request.getParameterValues("mascotas");   // null si no marcó ninguna

        Map<String, Integer> copia;
        synchronized (votos) {
            if (elegidas != null) {
                for (String m : elegidas) {
                    votos.computeIfPresent(m, (k, v) -> v + 1);       // ignora valores desconocidos
                }
            }
            copia = new LinkedHashMap<>(votos);   // se genera la página sobre una copia consistente
        }

        int total = 0;
        String masVotada = null;
        for (Map.Entry<String, Integer> e : copia.entrySet()) {
            total += e.getValue();
            if (masVotada == null || e.getValue() > copia.get(masVotada)) {
                masVotada = e.getKey();
            }
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Resultados</title></head><body>");
        out.println("<h1>Resultados de la encuesta</h1>");
        out.println("<table border='1'><tr><th>Mascota</th><th>Cantidad de votos</th></tr>");
        for (Map.Entry<String, Integer> e : copia.entrySet()) {
            out.println("<tr><td>" + e.getKey() + "</td><td>" + e.getValue() + "</td></tr>");
        }
        out.println("</table>");

        if (total == 0) {
            out.println("<p>Todavía no hay votos.</p>");
        } else {
            double porcentaje = copia.get(masVotada) * 100.0 / total;
            out.printf("<p>La mascota más votada es <b>%s</b> con el %.1f%% de los votos.</p>%n",
                    masVotada, porcentaje);
        }
        out.println("<a href='mascotas.html'>Volver a votar</a>");
        out.println("</body></html>");
    }
}
