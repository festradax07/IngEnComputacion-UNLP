package presupuestos.modelo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;

/**
 * Quien pide el presupuesto: nombre y email (el enunciado pide registrarlos en la BD).
 *
 * Relación bidireccional con Presupuesto: un visitante puede pedir muchos presupuestos.
 * El DUEÑO de la relación es Presupuesto (lado "muchos", tiene la FK visitante_id);
 * acá solo se indica mappedBy = "visitante" (el nombre del atributo en Presupuesto).
 * @OneToMany es LAZY por defecto: la lista se carga recién cuando se usa.
 */
@Entity
@NamedQuery(name = "Visitante.porEmail", query = "SELECT v FROM Visitante v WHERE v.email = :email")
public class Visitante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToMany(mappedBy = "visitante", cascade = CascadeType.ALL)
    private List<Presupuesto> presupuestos = new ArrayList<>();

    public Visitante() { }

    public Visitante(String nombre, String email) {
        this.nombre = nombre;
        this.email = email;
    }

    /** Mantiene los dos lados de la relación sincronizados en memoria. */
    public void agregarPresupuesto(Presupuesto p) {
        presupuestos.add(p);
        p.setVisitante(this);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Presupuesto> getPresupuestos() { return presupuestos; }
}
