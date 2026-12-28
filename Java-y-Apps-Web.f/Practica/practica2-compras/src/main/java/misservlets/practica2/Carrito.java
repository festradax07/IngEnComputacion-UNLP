package misservlets.practica2;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

/** El changuito del usuario. Vive en la sesión bajo el atributo "carrito". */
public class Carrito implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String ATRIBUTO = "carrito";

    private final Map<String, ItemCarrito> items = new LinkedHashMap<>();

    /** Recupera el carrito de la sesión o crea uno vacío y lo guarda. */
    public static Carrito de(HttpSession sesion) {
        Carrito c = (Carrito) sesion.getAttribute(ATRIBUTO);   // getAttribute devuelve Object: cast
        if (c == null) {
            c = new Carrito();
            sesion.setAttribute(ATRIBUTO, c);
        }
        return c;
    }

    /** Fija la cantidad de una golosina (0 la saca del carrito). */
    public void fijarCantidad(String nombre, int cantidad, double precioUnitario) {
        if (cantidad <= 0) {
            items.remove(nombre);
        } else {
            items.put(nombre, new ItemCarrito(nombre, cantidad, precioUnitario));
        }
    }

    public int cantidadDe(String nombre) {
        ItemCarrito i = items.get(nombre);
        return i == null ? 0 : i.getCantidad();
    }

    public Collection<ItemCarrito> getItems() { return items.values(); }

    public double getTotal() {
        return items.values().stream().mapToDouble(ItemCarrito::getSubtotal).sum();
    }
}
