package modelo;

import java.io.Serializable;
import java.time.LocalDate;

/** Reporte de avería de una bicicleta y su posterior reparación. */
public class ReporteFalla implements Serializable {

    private final String codigo;
    private final Bicicleta bicicleta;
    private final LocalDate fechaReporte;
    private final String componente;
    private final Severidad severidad;
    private final String descripcion;
    private boolean resuelto;
    private String detalleReparacion;
    private LocalDate fechaReparacion;

    public ReporteFalla(String codigo, Bicicleta bicicleta, LocalDate fechaReporte,
                        String componente, Severidad severidad, String descripcion) {
        if (bicicleta == null || fechaReporte == null || severidad == null) {
            throw new IllegalArgumentException("Bicicleta, fecha y severidad son obligatorias.");
        }
        if (componente == null || componente.isBlank()) {
            throw new IllegalArgumentException("El componente afectado es obligatorio.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción de la falla es obligatoria.");
        }
        this.codigo = codigo;
        this.bicicleta = bicicleta;
        this.fechaReporte = fechaReporte;
        this.componente = componente.trim();
        this.severidad = severidad;
        this.descripcion = descripcion.trim();
        this.resuelto = false;
        bicicleta.marcarHistorial();
    }

    /** Cambio de estado abierto -> resuelto. */
    public void marcarReparado(String detalle, LocalDate fecha) {
        if (resuelto) {
            throw new IllegalStateException("El reporte " + codigo + " ya fue reparado.");
        }
        if (detalle == null || detalle.isBlank()) {
            throw new IllegalArgumentException("El detalle de la reparación es obligatorio.");
        }
        if (fecha == null || fecha.isBefore(fechaReporte)) {
            throw new IllegalArgumentException("La fecha de reparación no puede ser anterior al reporte.");
        }
        this.detalleReparacion = detalle.trim();
        this.fechaReparacion = fecha;
        this.resuelto = true;
    }

    public String getCodigo() {
        return codigo;
    }

    public Bicicleta getBicicleta() {
        return bicicleta;
    }

    public LocalDate getFechaReporte() {
        return fechaReporte;
    }

    public String getComponente() {
        return componente;
    }

    public Severidad getSeveridad() {
        return severidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isResuelto() {
        return resuelto;
    }

    public String getDetalleReparacion() {
        return detalleReparacion;
    }

    public LocalDate getFechaReparacion() {
        return fechaReparacion;
    }

    @Override
    public String toString() {
        String estado = resuelto ? "Reparado " + fechaReparacion + " (" + detalleReparacion + ")" : "ABIERTO";
        return String.format("%-6s %-7s %s  %-12s %-9s %s | %s",
                codigo, bicicleta.getCodigo(), fechaReporte, componente, severidad, descripcion, estado);
    }
}
