package misservlets.practica5;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * P5 ej. 1 - Si el requerimiento no pertenece a una sesión (de un usuario logueado),
 * redirecciona a login.html; si pertenece, pasa el control al recurso destino.
 *
 * Responde la pregunta 3 de la P2 ("¿cómo rechazaría a un usuario que entra directo a
 * Productos?"): en vez de repetir el control en cada servlet, se hace UNA vez en un filtro
 * mapeado a /* (requerimiento no funcional = filtro).
 *
 * Excepciones: el enunciado pide excluir LoginUsr, pero también hay que excluir las páginas de
 * login; si no, la redirección a login.html volvería a pasar por el filtro -> bucle infinito.
 * La lista se configura con el init-param "excluidos" (se lee en init con FilterConfig).
 */
public class FiltroControlaSesion implements Filter {

    private Set<String> excluidos;

    @Override
    public void init(FilterConfig config) throws ServletException {
        excluidos = Arrays.stream(config.getInitParameter("excluidos").split(","))
                .map(String::trim).collect(Collectors.toSet());
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;     // el filtro recibe la interfaz genérica
        HttpServletResponse response = (HttpServletResponse) res;

        // Ruta dentro de la app, sin el context root ni el ;jsessionid
        String ruta = request.getRequestURI().substring(request.getContextPath().length());

        HttpSession sesion = request.getSession(false);              // false: NO crear sesión
        boolean logueado = sesion != null && sesion.getAttribute("usuario") != null;

        if (logueado || ruta.equals("/") || excluidos.contains(ruta)) {
            chain.doFilter(req, res);          // sigue la cadena: próximo filtro o el servlet destino
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html");
            // no se llama a chain.doFilter -> la cadena se corta y el servlet nunca se ejecuta
        }
    }
}
