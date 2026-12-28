package misservlets.practica5;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import misservlets.practica5.dao.Acceso;
import misservlets.practica5.dao.AccesoDAO;
import misservlets.practica5.dao.FactoryDAO;

/**
 * P5 ej. 2 - Registra en MySQL (JDBC + DataSource + DAO) cada requerimiento:
 * fecha y hora, IP del cliente, recurso solicitado y navegador (header User-Agent).
 *
 * Es el primer filtro de la cadena (orden del web.xml) para registrar TODOS los pedidos,
 * incluso los que después rechaza FiltroControlaSesion.
 * El filtro no sabe nada de SQL: solo usa la interfaz AccesoDAO.
 */
public class FiltroLogDeAccesos implements Filter {

    private AccesoDAO dao;
    private ServletContext contexto;

    @Override
    public void init(FilterConfig config) throws ServletException {
        contexto = config.getServletContext();   // FilterConfig solo está en init(): se guarda lo necesario
        dao = FactoryDAO.getAccesoDAO();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        String recurso = request.getRequestURI()
                + (request.getQueryString() != null ? "?" + request.getQueryString() : "");

        Acceso acceso = new Acceso(LocalDateTime.now(), request.getRemoteAddr(), recurso,
                request.getHeader("User-Agent"));
        try {
            dao.registrar(acceso);
        } catch (RuntimeException e) {
            // Si la base no está disponible, la aplicación igual tiene que funcionar
            contexto.log("No se pudo registrar el acceso a " + recurso, e);
        }

        chain.doFilter(req, res);
    }
}
