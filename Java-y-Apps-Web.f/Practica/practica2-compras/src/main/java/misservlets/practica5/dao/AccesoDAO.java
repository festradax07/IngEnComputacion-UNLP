package misservlets.practica5.dao;

import java.util.List;

/**
 * Patrón DAO: el resto de la aplicación solo conoce esta interfaz.
 * Si mañana se guardan los accesos con JPA o en un archivo, se cambia la implementación
 * (y la FactoryDAO) sin tocar el filtro.
 */
public interface AccesoDAO {
    void registrar(Acceso acceso);
    List<Acceso> ultimos(int cantidad);
}
