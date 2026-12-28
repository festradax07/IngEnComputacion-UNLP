package usuarios.dao;

import java.util.List;
import java.util.Optional;

import usuarios.modelo.Usuario;

/**
 * Contrato de acceso a datos de usuarios. El recurso REST depende de ESTA interfaz;
 * qué implementación recibe lo decide el binder de HK2 (AppConfig).
 * Para persistir en una BD real alcanza con una implementación JPA (como la de la P4).
 */
public interface UsuarioDAO {
    List<Usuario> listar();
    Optional<Usuario> buscar(Long id);
    Optional<Usuario> buscarPorDni(String dni);
    Usuario crear(Usuario u);
    Optional<Usuario> actualizar(Long id, Usuario u);
    boolean borrar(Long id);
}
