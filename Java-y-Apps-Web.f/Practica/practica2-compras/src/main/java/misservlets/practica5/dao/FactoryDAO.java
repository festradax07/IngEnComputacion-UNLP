package misservlets.practica5.dao;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Fábrica de DAOs: el único lugar que sabe QUÉ implementación se usa.
 *
 * El DataSource se busca por JNDI con el nombre lógico "jdbc/compras" (declarado como
 * <resource-ref> en el web.xml y configurado como <Resource> en META-INF/context.xml).
 * "java:comp/env/" es el prefijo estándar de los recursos de la componente.
 */
public final class FactoryDAO {
    private FactoryDAO() { }

    public static AccesoDAO getAccesoDAO() {
        try {
            DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/compras");
            return new AccesoDAOJdbc(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("No se encontró el DataSource jdbc/compras", e);
        }
    }
}
