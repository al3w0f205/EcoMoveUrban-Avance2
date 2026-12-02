package modelo;

/** Clasificación de una estación según su porcentaje de ocupación (RF-1.2). */
public enum EstadoOcupacion {
    DEFICITARIA("Deficitaria"),
    EQUILIBRADA("Equilibrada"),
    SATURADA("Saturada");

    private final String etiqueta;

    EstadoOcupacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
