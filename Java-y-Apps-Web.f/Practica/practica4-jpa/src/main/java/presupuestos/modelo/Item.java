package presupuestos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un ítem del casamiento con su precio (Salón, Catering, ...).
 * porPersona = true si el precio se multiplica por la cantidad de asistentes (catering, vino...).
 *
 * Requisitos de una entidad JPA: @Entity, un @Id, constructor sin argumentos (lo usa
 * Hibernate por reflection) y getters/setters. Todos los atributos son persistentes por defecto.
 */
@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT de MySQL
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    private double precio;

    private boolean porPersona;

    public Item() { }

    public Item(String nombre, double precio, boolean porPersona) {
        this.nombre = nombre;
        this.precio = precio;
        this.porPersona = porPersona;
    }

    /** Costo del ítem para una cantidad de asistentes dada. */
    public double costoPara(int asistentes) {
        return porPersona ? precio * asistentes : precio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public boolean isPorPersona() { return porPersona; }
    public void setPorPersona(boolean porPersona) { this.porPersona = porPersona; }
}
