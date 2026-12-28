package misservlets.practica2;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** P2 - Invalida la sesión y vuelve al login. No tiene pantalla. */
public class TerminarSesion extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);   // false: no crear una sesión solo para cerrarla
        if (sesion != null) {
            sesion.invalidate();                            // elimina la sesión y todos sus atributos
        }
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}
