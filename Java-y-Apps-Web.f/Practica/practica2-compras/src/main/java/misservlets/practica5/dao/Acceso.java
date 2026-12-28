package misservlets.practica5.dao;

import java.time.LocalDateTime;

/** Un registro de acceso al sitio (lo que guarda FiltroLogDeAccesos). */
public record Acceso(LocalDateTime fechaHora, String ip, String recurso, String navegador) { }
