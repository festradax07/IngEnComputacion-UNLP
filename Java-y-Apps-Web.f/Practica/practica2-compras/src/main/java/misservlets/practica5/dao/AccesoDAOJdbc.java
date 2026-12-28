package misservlets.practica5.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

/**
 * Implementación JDBC del DAO.
 *
 * - La conexión se pide al DataSource (pool de conexiones administrado por Tomcat), no a
 *   DriverManager: la app no conoce URL, usuario ni contraseña (están en META-INF/context.xml).
 * - close() sobre una conexión del pool NO la cierra: la DEVUELVE al pool. Por eso se usa
 *   try-with-resources y se pide una conexión por operación.
 * - PreparedStatement con "?" : sentencia precompilada y a prueba de SQL injection
 *   (el recurso y el User-Agent los controla el cliente).
 */
public class AccesoDAOJdbc implements AccesoDAO {

    private final DataSource ds;

    public AccesoDAOJdbc(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public void registrar(Acceso a) {
        String sql = "INSERT INTO acceso (fecha_hora, ip, recurso, navegador) VALUES (?, ?, ?, ?)";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(a.fechaHora()));
            ps.setString(2, a.ip());
            ps.setString(3, recortar(a.recurso()));
            ps.setString(4, recortar(a.navegador()));
            ps.executeUpdate();                       // INSERT/UPDATE/DELETE -> executeUpdate
        } catch (SQLException e) {
            throw new IllegalStateException("Error registrando acceso", e);
        }
    }

    @Override
    public List<Acceso> ultimos(int cantidad) {
        String sql = "SELECT fecha_hora, ip, recurso, navegador FROM acceso ORDER BY id DESC LIMIT ?";
        List<Acceso> lista = new ArrayList<>();
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            try (ResultSet rs = ps.executeQuery()) {   // SELECT -> executeQuery -> ResultSet
                while (rs.next()) {                     // el cursor arranca ANTES de la primera fila
                    lista.add(new Acceso(rs.getTimestamp("fecha_hora").toLocalDateTime(),
                            rs.getString("ip"), rs.getString("recurso"), rs.getString("navegador")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error leyendo accesos", e);
        }
        return lista;
    }

    private static String recortar(String s) {
        return s == null || s.length() <= 500 ? s : s.substring(0, 500);
    }
}
