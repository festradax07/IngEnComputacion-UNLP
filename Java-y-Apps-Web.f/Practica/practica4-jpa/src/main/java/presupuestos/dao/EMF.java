package presupuestos.dao;

import java.util.Map;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Mantiene el ÚNICO EntityManagerFactory de la aplicación (es costoso de crear: lee las
 * entidades, arma el pool, valida el esquema). Lo crea y lo cierra el listener InicializaJPA.
 */
public final class EMF {
    private static EntityManagerFactory emf;

    private EMF() { }

    public static synchronized void iniciar() {
        if (emf == null) {
            // Se pisa la URL del persistence.xml para poder correr en Docker (db.host=mysql)
            String host = System.getProperty("db.host", "localhost");
            emf = Persistence.createEntityManagerFactory("presupuestos", Map.of(
                    "jakarta.persistence.jdbc.url",
                    "jdbc:mysql://" + host + ":3306/bodas_servicio?serverTimezone=America/Argentina/Buenos_Aires"));
        }
    }

    public static EntityManagerFactory get() {
        if (emf == null) iniciar();
        return emf;
    }

    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) emf.close();
        emf = null;
    }
}
