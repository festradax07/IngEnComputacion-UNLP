package presupuestos.dao;

import java.util.List;

/**
 * Patrón DAO: operaciones comunes de acceso a datos, independientes de la tecnología.
 * Los servlets solo conocen estas interfaces; no saben que abajo hay JPA/Hibernate.
 */
public interface GenericDAO<T> {
    T persistir(T entidad);
    T actualizar(T entidad);
    void borrar(Long id);
    T recuperar(Long id);
    List<T> recuperarTodos(String columnOrden);
}
