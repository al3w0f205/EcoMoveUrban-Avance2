package modelo;

/** Estados de una orden de traslado (redistribución). */
public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EJECUTADA("Ejecutada"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
