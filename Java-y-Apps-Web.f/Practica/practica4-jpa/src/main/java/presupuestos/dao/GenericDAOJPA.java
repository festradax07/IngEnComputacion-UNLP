package presupuestos.dao;

import java.util.List;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

/**
 * Implementación JPA del DAO genérico.
 * Un EntityManager por operación (es liviano y NO es thread-safe); el EntityManagerFactory es uno
 * para toda la aplicación (EMF.get()).
 */
public class GenericDAOJPA<T> implements GenericDAO<T> {

    protected final Class<T> clase;

    public GenericDAOJPA(Class<T> clase) {
        this.clase = clase;
    }

    /** Ejecuta una operación dentro de una transacción: commit si sale bien, rollback si falla. */
    protected <R> R enTransaccion(Function<EntityManager, R> operacion) {
        EntityManager em = EMF.get().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = operacion.apply(em);
            tx.commit();             // acá se hace el flush: los INSERT/UPDATE van a la BD
            return resultado;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();              // las entidades quedan DETACHED
        }
    }

    /** Para consultas: no hace falta transacción. */
    protected <R> R consultar(Function<EntityManager, R> consulta) {
        EntityManager em = EMF.get().createEntityManager();
        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }

    @Override
    public T persistir(T entidad) {
        // persist: la entidad pasa de NEW a MANAGED; al commit se hace el INSERT
        return enTransaccion(em -> { em.persist(entidad); return entidad; });
    }

    @Override
    public T actualizar(T entidad) {
        // merge: copia el estado de una entidad DETACHED a una MANAGED y la devuelve
        return enTransaccion(em -> em.merge(entidad));
    }

    @Override
    public void borrar(Long id) {
        enTransaccion(em -> {
            T e = em.find(clase, id);
            if (e != null) em.remove(e);       // MANAGED -> REMOVED; DELETE al commit
            return null;
        });
    }

    @Override
    public T recuperar(Long id) {
        return consultar(em -> em.find(clase, id));
    }

    @Override
    public List<T> recuperarTodos(String columnOrden) {
        // JPQL: se consulta sobre la ENTIDAD (nombre de la clase), no sobre la tabla
        String jpql = "SELECT e FROM " + clase.getSimpleName() + " e ORDER BY e." + columnOrden;
        return consultar(em -> em.createQuery(jpql, clase).getResultList());
    }
}
