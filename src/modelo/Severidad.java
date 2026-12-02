package modelo;

/**
 * Severidad de una falla. Cada nivel tiene una penalización que se resta
 * al índice de condición de la bicicleta (RF-4.2).
 */
public enum Severidad {
    LEVE("Leve", 5),
    MODERADA("Moderada", 15),
    CRITICA("Crítica", 40);

    private final String etiqueta;
    private final int penalizacion;

    Severidad(String etiqueta, int penalizacion) {
        this.etiqueta = etiqueta;
        this.penalizacion = penalizacion;
    }

    public int getPenalizacion() {
        return penalizacion;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
