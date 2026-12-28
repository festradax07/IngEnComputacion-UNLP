package misservlets.practica5;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

/**
 * P5 ej. 3 - Analiza el header HTTP Accept-Language (ej: "en-US,en;q=0.9,es;q=0.8") y deja en el
 * request el nombre del archivo de textos a usar: atributo "archivoTextos" = "texto_en.properties".
 *
 * request.getLocales() devuelve los idiomas del header ya ordenados por preferencia (q),
 * así que se toma el primero que tengamos traducido. Si ninguno, español.
 * El atributo es de alcance REQUEST: lo lee el servlet LoginMultilenguaje en ese mismo pedido.
 */
public class FiltroLenguajeDelCliente implements Filter {

    private static final Set<String> SOPORTADOS = Set.of("es", "en", "pt");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        String idioma = "es";
        Enumeration<Locale> preferidos = req.getLocales();
        while (preferidos.hasMoreElements()) {
            String l = preferidos.nextElement().getLanguage();
            if (SOPORTADOS.contains(l)) {
                idioma = l;
                break;
            }
        }
        req.setAttribute("archivoTextos", "texto_" + idioma + ".properties");
        chain.doFilter(req, res);
    }
}
