package presupuestos.dao;

import java.util.List;

import presupuestos.modelo.Presupuesto;
import presupuestos.modelo.Visitante;

public class VisitanteDAOJPA extends GenericDAOJPA<Visitante> implements VisitanteDAO {

    public VisitanteDAOJPA() {
        super(Visitante.class);
    }

    @Override
    public Visitante recuperarPorEmail(String email) {
        // NamedQuery declarada en la entidad. getResultList en vez de getSingleResult para no
        // tener que atrapar NoResultException cuando no existe.
        List<Visitante> r = consultar(em -> em.createNamedQuery("Visitante.porEmail", Visitante.class)
                .setParameter("email", email).getResultList());
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public Presupuesto registrarPresupuesto(String nombre, String email, Presupuesto presupuesto) {
        return enTransaccion(em -> {
            List<Visitante> r = em.createNamedQuery("Visitante.porEmail", Visitante.class)
                    .setParameter("email", email).getResultList();
            Visitante v = r.isEmpty() ? new Visitante(nombre, email) : r.get(0);
            v.setNombre(nombre);              // si ya existía y está MANAGED, el cambio se guarda solo
            v.agregarPresupuesto(presupuesto);
            if (v.getId() == null) {
                em.persist(v);                // cascade = ALL: persiste también el presupuesto
            } else {
                em.persist(presupuesto);
            }
            return presupuesto;
        });
    }
}
