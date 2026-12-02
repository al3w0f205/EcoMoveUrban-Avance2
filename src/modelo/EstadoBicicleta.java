package modelo;

/** Estados posibles de una bicicleta dentro del sistema. */
public enum EstadoBicicleta {
    DISPONIBLE("Disponible"),
    EN_USO("En uso"),
    MANTENIMIENTO("Mantenimiento");

    private final String etiqueta;

    EstadoBicicleta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
