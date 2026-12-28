package misservlets.practica2;

import java.io.Serializable;

/**
 * Una línea del changuito: nombre, cantidad y precio unitario (lo que pide guardar la P2).
 * Es Serializable porque se guarda en la HttpSession: si la aplicación se distribuyera en un
 * cluster (<distributable/>), los atributos de sesión deben poder serializarse para replicarse.
 */
public class ItemCarrito implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private int cantidad;
    private final double precioUnitario;

    public ItemCarrito(String nombre, int cantidad, double precioUnitario) {
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return cantidad * precioUnitario; }
}
