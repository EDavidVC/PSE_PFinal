package pe.davidvelz.mmarket.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Usuario {

    private final int id;
    private final String username;
    private final String passwordHash;
    private final String nombre;
    private final Rol rol;
    private final boolean activo;
    private final int intentosFallidos;
    private final boolean bloqueado;

    /** Tiempo límite de inactividad en minutos (NULL = usar default del sistema). */
    private final Integer tiempoLimiteInactividad;
    /** Tiempo total de sesión en minutos (NULL = ilimitado). */
    private final Integer tiempoTotalSesion;
    /** Fecha y hora en que inició la sesión actual. */
    private final LocalDateTime fechaInicioSesion;
    /** Fecha y hora de la última acción del usuario. */
    private final LocalDateTime fechaUltimaActividad;
    private final Turno turno;
    private final LocalTime turnoInicio;
    private final LocalTime turnoFin;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    public Usuario(int id, String username, String passwordHash, String nombre, Rol rol,
                   boolean activo, int intentosFallidos, boolean bloqueado) {
        this(id, username, passwordHash, nombre, rol, activo, intentosFallidos, bloqueado,
                null, null, null, null);
    }

    public Usuario(int id, String username, String passwordHash, String nombre, Rol rol,
                   boolean activo, int intentosFallidos, boolean bloqueado,
                   Integer tiempoLimiteInactividad, Integer tiempoTotalSesion,
                   LocalDateTime fechaInicioSesion, LocalDateTime fechaUltimaActividad) {
        this(id, username, passwordHash, nombre, rol, activo, intentosFallidos, bloqueado,
                tiempoLimiteInactividad, tiempoTotalSesion, Turno.SIN_TURNO, null, null,
                fechaInicioSesion, fechaUltimaActividad);
    }

    public Usuario(int id, String username, String passwordHash, String nombre, Rol rol,
                   boolean activo, int intentosFallidos, boolean bloqueado,
                   Integer tiempoLimiteInactividad, Integer tiempoTotalSesion,
                   Turno turno, LocalTime turnoInicio, LocalTime turnoFin,
                   LocalDateTime fechaInicioSesion, LocalDateTime fechaUltimaActividad) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nombre = nombre;
        this.rol = rol;
        this.activo = activo;
        this.intentosFallidos = intentosFallidos;
        this.bloqueado = bloqueado;
        this.tiempoLimiteInactividad = tiempoLimiteInactividad;
        this.tiempoTotalSesion = tiempoTotalSesion;
        this.turno = turno == null ? Turno.SIN_TURNO : turno;
        this.turnoInicio = turnoInicio;
        this.turnoFin = turnoFin;
        this.fechaInicioSesion = fechaInicioSesion;
        this.fechaUltimaActividad = fechaUltimaActividad;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public boolean isBloqueado() { return bloqueado; }

    public Integer getTiempoLimiteInactividad() { return tiempoLimiteInactividad; }
    public Integer getTiempoTotalSesion() { return tiempoTotalSesion; }
    public LocalDateTime getFechaInicioSesion() { return fechaInicioSesion; }
    public LocalDateTime getFechaUltimaActividad() { return fechaUltimaActividad; }
    public Turno getTurno() { return turno; }
    public LocalTime getTurnoInicio() { return turnoInicio; }
    public LocalTime getTurnoFin() { return turnoFin; }

    public LocalTime getInicioTurnoEfectivo() {
        return turno == Turno.PERSONALIZADO ? turnoInicio : turno.getInicio();
    }

    public LocalTime getFinTurnoEfectivo() {
        return turno == Turno.PERSONALIZADO ? turnoFin : turno.getFin();
    }

    public String describirTurno() {
        if (!turno.restringe()) {
            return turno.getEtiqueta();
        }
        LocalTime inicio = getInicioTurnoEfectivo();
        LocalTime fin = getFinTurnoEfectivo();
        if (inicio == null || fin == null) {
            return turno.getEtiqueta();
        }
        return turno.getEtiqueta() + " " + inicio.format(FORMATO_HORA)
                + "–" + fin.format(FORMATO_HORA);
    }

    public boolean estaEnTurno(LocalTime hora) {
        if (!turno.restringe()) {
            return true;
        }
        LocalTime inicio = getInicioTurnoEfectivo();
        LocalTime fin = getFinTurnoEfectivo();
        if (inicio == null || fin == null || inicio.equals(fin)) {
            return true;
        }
        if (inicio.isBefore(fin)) {
            return !hora.isBefore(inicio) && hora.isBefore(fin);
        }
        return !hora.isBefore(inicio) || hora.isBefore(fin);
    }

    /** Devuelve una copia de este usuario con la fecha de última actividad actualizada. */
    public Usuario conUltimaActividad(LocalDateTime ahora) {
        return new Usuario(id, username, passwordHash, nombre, rol, activo,
                intentosFallidos, bloqueado,
                tiempoLimiteInactividad, tiempoTotalSesion,
                turno, turnoInicio, turnoFin,
                fechaInicioSesion, ahora);
    }

    @Override
    public String toString() {
        return nombre + " (" + rol.getEtiqueta() + ")";
    }
}
