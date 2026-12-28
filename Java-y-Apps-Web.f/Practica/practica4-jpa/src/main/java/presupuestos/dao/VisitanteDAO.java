package presupuestos.dao;

import presupuestos.modelo.Presupuesto;
import presupuestos.modelo.Visitante;

public interface VisitanteDAO extends GenericDAO<Visitante> {
    /** Busca por email; devuelve null si no existe. */
    Visitante recuperarPorEmail(String email);

    /** Registra el presupuesto para el visitante con ese email (lo crea si es nuevo). */
    Presupuesto registrarPresupuesto(String nombre, String email, Presupuesto presupuesto);
}
