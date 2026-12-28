package presupuestos.listeners;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import presupuestos.dao.EMF;
import presupuestos.dao.FactoryDAO;
import presupuestos.dao.ItemDAO;
import presupuestos.modelo.Item;

/**
 * Listener de contexto (tema de la P3) aplicado a JPA:
 *  - al arrancar la app crea el EntityManagerFactory y carga los ítems si la tabla está vacía;
 *  - al bajarla cierra el EMF (libera las conexiones). Antes nunca se cerraba.
 */
@WebListener
public class InicializaJPA implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        EMF.iniciar();
        ItemDAO dao = FactoryDAO.getItemDAO();
        if (dao.contar() == 0) {
            dao.persistir(new Item("Salón", 2_500_000, false));
            dao.persistir(new Item("Catering (por persona)", 45_000, true));
            dao.persistir(new Item("Barra libre (por persona)", 15_000, true));
            dao.persistir(new Item("Vino (por persona)", 6_000, true));
            dao.persistir(new Item("Champagne (por persona)", 4_000, true));
            dao.persistir(new Item("Torta (por persona)", 3_500, true));
            dao.persistir(new Item("Animación de la boda y DJ", 900_000, false));
            dao.persistir(new Item("Ceremonia (flores, decoración, sillas, mesa, alfombra)", 700_000, false));
            dao.persistir(new Item("Invitaciones (por persona)", 2_000, true));
            dao.persistir(new Item("Alianzas", 600_000, false));
            dao.persistir(new Item("Servicio de video y fotografía", 1_200_000, false));
            sce.getServletContext().log("Ítems iniciales cargados");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        EMF.cerrar();
    }
}
