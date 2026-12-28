package usuarios.rest;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

import jakarta.inject.Singleton;
import jakarta.ws.rs.ApplicationPath;
import usuarios.dao.UsuarioDAO;
import usuarios.dao.UsuarioDAOMemoria;

/**
 * Configuración de Jersey SOLO con una clase (opción 3 de la teoría, sin web.xml).
 *
 * @ApplicationPath("/api"): todos los recursos quedan bajo /usuarios-rest/api/...
 * Funciona porque Jersey trae un ServletContainerInitializer: al arrancar, Tomcat le avisa,
 * Jersey encuentra esta subclase de ResourceConfig y registra su servlet programáticamente.
 */
@ApplicationPath("/api")
public class AppConfig extends ResourceConfig {

    public AppConfig() {
        packages("usuarios.rest");       // escanea recursos (@Path) y providers (@Provider)

        // Binder de HK2: "cuando alguien pida @Inject UsuarioDAO, dale UsuarioDAOMemoria".
        // in(Singleton.class): una sola instancia para toda la app (si no, una por inyección).
        register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(UsuarioDAOMemoria.class).to(UsuarioDAO.class).in(Singleton.class);
            }
        });
    }
}
