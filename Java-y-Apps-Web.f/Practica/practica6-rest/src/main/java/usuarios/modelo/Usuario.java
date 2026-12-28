package usuarios.modelo;

/**
 * Usuario del sistema. Es un POJO: Jackson lo convierte a/desde JSON usando los getters y
 * setters, por eso necesita constructor sin argumentos.
 * Los datos son los que pide la registración de la P8: DNI, apellido y nombres, domicilio,
 * género y email; más perfil y habilitado (los usuarios nuevos esperan la habilitación del admin).
 */
public class Usuario {

    private Long id;
    private String dni;
    private String apellido;
    private String nombres;
    private String domicilio;
    private String genero;
    private String email;
    private Perfil perfil = Perfil.REFERENTE_ORGANIZACION;
    private boolean habilitado;

    public Usuario() { }

    public Usuario(String dni, String apellido, String nombres, String domicilio, String genero,
                   String email, Perfil perfil, boolean habilitado) {
        this.dni = dni;
        this.apellido = apellido;
        this.nombres = nombres;
        this.domicilio = domicilio;
        this.genero = genero;
        this.email = email;
        this.perfil = perfil;
        this.habilitado = habilitado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String domicilio) { this.domicilio = domicilio; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public boolean isHabilitado() { return habilitado; }
    public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }
}
