package usuarios.dao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import usuarios.modelo.Perfil;
import usuarios.modelo.Usuario;

/**
 * Implementación en memoria (la práctica es sobre REST, no sobre persistencia).
 * Se registra como SINGLETON: una única instancia atiende pedidos concurrentes, por eso
 * usa estructuras thread-safe (ConcurrentHashMap, AtomicLong).
 */
public class UsuarioDAOMemoria implements UsuarioDAO {

    private final Map<Long, Usuario> usuarios = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    public UsuarioDAOMemoria() {
        crear(new Usuario("30111222", "Pérez", "Ana", "Calle 7 N° 776, La Plata", "Femenino",
                "ana.perez@unlp.edu.ar", Perfil.ADMINISTRADOR, true));
        crear(new Usuario("28999888", "Gómez", "Carlos", "Calle 50 N° 120, La Plata", "Masculino",
                "cgomez@csu.unlp.edu.ar", Perfil.PERSONAL_SALUD, true));
        crear(new Usuario("40555666", "Ríos", "Lucía", "Montevideo 1500, Berisso", "Femenino",
                "lucia.rios@gmail.com", Perfil.REFERENTE_ORGANIZACION, false));
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> l = new ArrayList<>(usuarios.values());
        l.sort(Comparator.comparing(Usuario::getId));
        return l;
    }

    @Override
    public Optional<Usuario> buscar(Long id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorDni(String dni) {
        return usuarios.values().stream().filter(u -> u.getDni().equals(dni)).findFirst();
    }

    @Override
    public Usuario crear(Usuario u) {
        u.setId(secuencia.incrementAndGet());     // el SERVIDOR genera el id (y la URI)
        usuarios.put(u.getId(), u);
        return u;
    }

    @Override
    public Optional<Usuario> actualizar(Long id, Usuario u) {
        if (!usuarios.containsKey(id)) return Optional.empty();
        u.setId(id);                               // el id lo manda la URI, no el body
        usuarios.put(id, u);
        return Optional.of(u);
    }

    @Override
    public boolean borrar(Long id) {
        return usuarios.remove(id) != null;
    }
}
