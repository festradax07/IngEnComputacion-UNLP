package presupuestos.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

/**
 * Extra (el enunciado solo pide registrar nombre y email): se guarda cada presupuesto
 * pedido, con los ítems elegidos, para practicar relaciones.
 *
 * - @ManyToOne Visitante: dueño de la relación (columna visitante_id). EAGER por defecto.
 * - @ManyToMany Item: unidireccional (Item no conoce a Presupuesto). Necesita tabla
 *   intermedia, que se nombra con @JoinTable. LAZY por defecto.
 */
@Entity
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;

    private int cantidadAsistentes;

    private double total;

    @ManyToOne(optional = false)
    @JoinColumn(name = "visitante_id")
    private Visitante visitante;

    @ManyToMany
    @JoinTable(name = "presupuesto_item",
               joinColumns = @JoinColumn(name = "presupuesto_id"),
               inverseJoinColumns = @JoinColumn(name = "item_id"))
    private List<Item> items = new ArrayList<>();

    public Presupuesto() { }

    public Presupuesto(int cantidadAsistentes, List<Item> items) {
        this.fecha = LocalDateTime.now();
        this.cantidadAsistentes = cantidadAsistentes;
        this.items = new ArrayList<>(items);
        this.total = items.stream().mapToDouble(i -> i.costoPara(cantidadAsistentes)).sum();
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public int getCantidadAsistentes() { return cantidadAsistentes; }
    public double getTotal() { return total; }
    public Visitante getVisitante() { return visitante; }
    public void setVisitante(Visitante visitante) { this.visitante = visitante; }
    public List<Item> getItems() { return items; }
}
