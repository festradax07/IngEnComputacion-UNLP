package presupuestos.dao;

import java.util.List;

import presupuestos.modelo.Item;

public interface ItemDAO extends GenericDAO<Item> {
    List<Item> recuperarPorIds(List<Long> ids);
    long contar();
}
