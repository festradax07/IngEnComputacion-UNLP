package misservlets.practica5;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * P5 ej. 3 - Genera el formulario de login con los textos del archivo .properties que eligió
 * FiltroLenguajeDelCliente (atributo de request "archivoTextos").
 * Los archivos están en /WEB-INF/idiomas (no accesibles desde el navegador) y tienen pares clave=valor.
 * El formulario envía a LoginUsr, igual que login.html.
 */
public class LoginMultilenguaje extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String archivo = (String) request.getAttribute("archivoTextos");
        if (archivo == null) archivo = "texto_es.properties";   // por si el filtro no se aplicó

        Properties t = new Properties();
        try (InputStream is = getServletContext().getResourceAsStream("/WEB-INF/idiomas/" + archivo)) {
            t.load(new InputStreamReader(is, StandardCharsets.UTF_8));   // UTF-8 para acentos y ñ
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>" + t.getProperty("tit") + "</title></head><body>");
        out.println("<h1>" + t.getProperty("tit") + "</h1>");
        out.println("<form method='post' action='" + request.getContextPath() + "/LoginUsr'>");
        out.println(t.getProperty("usr") + ": <input type='text' name='usuario'><br><br>");
        out.println(t.getProperty("pwd") + ": <input type='password' name='clave'><br><br>");
        out.println(t.getProperty("nom") + ": <input type='text' name='apellidoNombres'><br><br>");
        out.println(t.getProperty("dir") + ": <input type='text' name='direccion'><br><br>");
        out.println("<input type='submit' value='" + t.getProperty("btn") + "'>");
        out.println("</form><p><small>" + t.getProperty("idioma") + ": " + archivo + "</small></p>");
        out.println("</body></html>");
    }
}
