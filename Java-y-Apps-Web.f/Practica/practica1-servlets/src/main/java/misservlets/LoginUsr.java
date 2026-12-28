package misservlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Ejercicio 4: valida usuario y contraseña contra dos arreglos que son variables de instancia.
 * Las posiciones se corresponden: usuarios[i] tiene la contraseña claves[i].
 * Las variables solo se leen, así que compartirlas entre threads no trae problemas.
 */
public class LoginUsr extends HttpServlet {

    private String[] usuarios;
    private String[] claves;

    @Override
    public void init() throws ServletException {
        usuarios = new String[] {"admin", "francisco", "invitado"};
        claves   = new String[] {"admin", "1234",      "invitado"};
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String usuario = request.getParameter("usuario");
        String clave = request.getParameter("clave");

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Login</title></head><body>");

        if (esValido(usuario, clave)) {
            out.println("<h1>Bienvenido " + Html.escapar(usuario) + "</h1>");
            out.println("<p>Usted es un usuario válido.</p>");
        } else {
            out.println("<h1>Error</h1>");
            out.println("<p>Los datos ingresados no son válidos.</p>");
            out.println("<a href='login.html'>Volver a ingresar</a>");
        }
        out.println("</body></html>");
    }

    private boolean esValido(String usuario, String clave) {
        if (usuario == null || clave == null) return false;
        for (int i = 0; i < usuarios.length; i++) {
            if (usuarios[i].equals(usuario) && claves[i].equals(clave)) {
                return true;
            }
        }
        return false;
    }
}
