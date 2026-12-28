package misservlets.practica2;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * P2 - Autentica al usuario.
 * init() carga la Hashtable "logins" (clave = usuario, valor = contraseña) con los
 * <init-param> que tiene este servlet en el web.xml.
 */
public class LoginUsr extends HttpServlet {

    private Hashtable<String, String> logins;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);   // si se sobreescribe init(ServletConfig) hay que llamar a super
        logins = new Hashtable<>();
        Enumeration<String> nombres = config.getInitParameterNames();
        while (nombres.hasMoreElements()) {
            String usuario = nombres.nextElement();
            logins.put(usuario, config.getInitParameter(usuario));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String usuario = request.getParameter("usuario");
        String clave = request.getParameter("clave");

        if (usuario != null && clave != null && clave.equals(logins.get(usuario))) {
            // Usuario válido: se recupera (o crea) la sesión y se guardan TODOS sus datos
            HttpSession sesion = request.getSession(true);
            sesion.setAttribute("usuario", usuario);
            sesion.setAttribute("apellidoNombres", request.getParameter("apellidoNombres"));
            sesion.setAttribute("direccion", request.getParameter("direccion"));

            // sendRedirect = respuesta 302: el NAVEGADOR hace un nuevo pedido a /compras/productos.
            // encodeRedirectURL agrega ;jsessionid=... si el navegador no acepta cookies (ej. 2).
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/productos"));
        } else {
            // Inválido: vuelve al formulario para corregir los datos
            response.sendRedirect(request.getContextPath() + "/login.html?error=1");
        }
    }
}
