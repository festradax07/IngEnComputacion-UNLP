package presupuestos.dao;

/** Único lugar que decide qué implementación de cada DAO se usa. */
public final class FactoryDAO {
    private FactoryDAO() { }

    public static ItemDAO getItemDAO() { return new ItemDAOJPA(); }

    public static VisitanteDAO getVisitanteDAO() { return new VisitanteDAOJPA(); }
}
