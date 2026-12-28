package presupuestos.dao;

import java.util.List;

import presupuestos.modelo.Item;

public class ItemDAOJPA extends GenericDAOJPA<Item> implements ItemDAO {

    public ItemDAOJPA() {
        super(Item.class);
    }

    @Override
    public List<Item> recuperarPorIds(List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        // TypedQuery con parámetro con nombre (:ids). No hace falta castear el resultado.
        return consultar(em -> em.createQuery("SELECT i FROM Item i WHERE i.id IN :ids", Item.class)
                .setParameter("ids", ids)
                .getResultList());
    }

    @Override
    public long contar() {
        return consultar(em -> em.createQuery("SELECT COUNT(i) FROM Item i", Long.class).getSingleResult());
    }
}
