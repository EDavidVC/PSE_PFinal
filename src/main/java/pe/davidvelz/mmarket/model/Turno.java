package pe.davidvelz.mmarket.model;

import java.time.LocalTime;

public enum Turno {

    MANANA("Mañana", LocalTime.of(7, 0), LocalTime.of(13, 0)),
    TARDE("Tarde", LocalTime.of(13, 0), LocalTime.of(21, 0)),
    PERSONALIZADO("Personalizado", null, null),
    SIN_TURNO("Sin turno", null, null);

    private final String etiqueta;
    private final LocalTime inicio;
    private final LocalTime fin;

    Turno(String etiqueta, LocalTime inicio, LocalTime fin) {
        this.etiqueta = etiqueta;
        this.inicio = inicio;
        this.fin = fin;
    }

    public String getEtiqueta() { return etiqueta; }
    public LocalTime getInicio() { return inicio; }
    public LocalTime getFin() { return fin; }

    public boolean restringe() {
        return this != SIN_TURNO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
