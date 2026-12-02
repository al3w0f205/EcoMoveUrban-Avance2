package modelo;

import java.io.Serializable;

/**
 * Clase abstracta base de la flota. Define los datos comunes y el
 * comportamiento que las subclases especializan (herencia y polimorfismo).
 */
public abstract class Bicicleta implements Serializable {

    private final String codigo;
    private String modelo;
    private double kilometraje;
    private double kmDesdeServicio;
    private EstadoBicicleta estado;
    private Estacion estacionActual;
    private boolean conHistorial;

    protected Bicicleta(String codigo, String modelo, double kilometrajeInicial) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la bicicleta es obligatorio.");
        }
        if (kilometrajeInicial < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo.");
        }
        this.codigo = codigo.trim().toUpperCase();
        setModelo(modelo);
        this.kilometraje = kilometrajeInicial;
        this.kmDesdeServicio = kilometrajeInicial;
        this.estado = EstadoBicicleta.DISPONIBLE;
    }

    /** Tipo legible de la bicicleta (Convencional / Eléctrica). */
    public abstract String getTipo();

    /** Una bicicleta se presta solo si está Disponible. Las subclases agregan condiciones. */
    public boolean puedePrestarse() {
        return estado == EstadoBicicleta.DISPONIBLE;
    }

    /** Suma un recorrido al kilometraje total y al acumulado desde el último servicio. */
    public void registrarRecorrido(double km) {
        if (km < 0) {
            throw new IllegalArgumentException("La distancia recorrida no puede ser negativa.");
        }
        kilometraje += km;
        kmDesdeServicio += km;
    }

    /** Reinicia el contador de kilómetros tras un mantenimiento preventivo. */
    public void registrarServicio() {
        kmDesdeServicio = 0;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo de la bicicleta es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public double getKilometraje() {
        return kilometraje;
    }

    public double getKmDesdeServicio() {
        return kmDesdeServicio;
    }

    public EstadoBicicleta getEstado() {
        return estado;
    }

    public void setEstado(EstadoBicicleta estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Estacion getEstacionActual() {
        return estacionActual;
    }

    /** Visibilidad de paquete: solo Estacion mantiene esta referencia sincronizada. */
    void setEstacionActual(Estacion estacionActual) {
        this.estacionActual = estacionActual;
    }

    /** true si la bicicleta ya participó en viajes o tiene reportes de falla. */
    public boolean tieneHistorial() {
        return conHistorial;
    }

    /** Visibilidad de paquete: la marcan Viaje y ReporteFalla al crearse. */
    void marcarHistorial() {
        this.conHistorial = true;
    }

    /** Corrige el kilometraje total; no puede ser menor a los km desde el último servicio. */
    public void corregirKilometraje(double km) {
        if (km < 0 || km > 100000) {
            throw new IllegalArgumentException("El kilometraje debe estar entre 0 y 100000 km.");
        }
        if (km < kmDesdeServicio) {
            throw new IllegalArgumentException(String.format(
                    "El kilometraje (%.1f) no puede ser menor a los km desde el último servicio (%.1f).",
                    km, kmDesdeServicio));
        }
        this.kilometraje = km;
    }

    public String getUbicacion() {
        return estacionActual == null ? "(en circulación)" : estacionActual.getCodigo();
    }

    @Override
    public String toString() {
        return String.format("%-7s %-12s %-18s %-14s %8.1f km  %s",
                codigo, getTipo(), modelo, estado, kilometraje, getUbicacion());
    }
}
