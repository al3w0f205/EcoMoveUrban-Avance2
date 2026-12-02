package negocio;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Bicicleta;
import modelo.EstadoBicicleta;
import modelo.ReporteFalla;
import modelo.Severidad;

/**
 * Módulo 4 - Mantenimiento Preventivo (Responsable: Llerena Viracocha, Alex).
 * RF-4.1 registro de fallas y reparaciones. RF-4.2 índice de condición y bloqueo preventivo.
 */
public class GestorMantenimiento implements Serializable {

    /** Penalización por km desde el último servicio. */
    public static final double FACTOR_KM = 0.04;

    private final ArrayList<ReporteFalla> reportes = new ArrayList<>();
    private final GestorBicicletas gestorBicicletas;
    private double umbralPreventivo = 70.0;
    private int contadorReportes = 0;

    public GestorMantenimiento(GestorBicicletas gestorBicicletas) {
        this.gestorBicicletas = gestorBicicletas;
    }

    // ---------------- RF-4.1 ----------------

    public ReporteFalla registrarFalla(String codigoBici, LocalDate fecha, String componente,
                                       Severidad severidad, String descripcion) throws ReglaNegocioException {
        Bicicleta bici = gestorBicicletas.buscar(codigoBici);
        if (bici.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("La bicicleta " + bici.getCodigo()
                    + " está en uso; registre la falla cuando sea devuelta.");
        }
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del reporte no puede ser futura.");
        }
        contadorReportes++;
        ReporteFalla r = new ReporteFalla(String.format("F%03d", contadorReportes), bici, fecha,
                componente, severidad, descripcion);
        reportes.add(r);
        if (severidad == Severidad.CRITICA) {
            bici.setEstado(EstadoBicicleta.MANTENIMIENTO);   // bloqueo automático
        }
        return r;
    }

    public ReporteFalla buscarReporte(String codigo) throws ReglaNegocioException {
        for (ReporteFalla r : reportes) {
            if (r.getCodigo().equalsIgnoreCase(codigo == null ? "" : codigo.trim())) {
                return r;
            }
        }
        throw new ReglaNegocioException("No existe el reporte " + codigo + ".");
    }

    /**
     * Registra la reparación de un reporte. Si la bicicleta ya no tiene fallas
     * críticas abiertas, vuelve a quedar Disponible.
     */
    public ReporteFalla registrarReparacion(String codigoReporte, String detalle, LocalDate fecha)
            throws ReglaNegocioException {
        ReporteFalla r = buscarReporte(codigoReporte);
        if (r.isResuelto()) {
            throw new ReglaNegocioException("El reporte " + r.getCodigo() + " ya fue reparado.");
        }
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de reparación no puede ser futura.");
        }
        r.marcarReparado(detalle, fecha);
        Bicicleta bici = r.getBicicleta();
        if (bici.getEstado() == EstadoBicicleta.MANTENIMIENTO && !tieneFallaCriticaAbierta(bici)) {
            bici.setEstado(EstadoBicicleta.DISPONIBLE);
        }
        return r;
    }

    /** Mantenimiento preventivo completo: reinicia km desde el servicio. */
    public void registrarServicioPreventivo(String codigoBici) throws ReglaNegocioException {
        Bicicleta bici = gestorBicicletas.buscar(codigoBici);
        if (bici.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("No se puede dar servicio a una bicicleta en uso.");
        }
        if (tieneFallaCriticaAbierta(bici)) {
            throw new ReglaNegocioException("Primero repare las fallas críticas abiertas de " + bici.getCodigo() + ".");
        }
        bici.registrarServicio();
    }

    public ArrayList<ReporteFalla> historial(String codigoBici) throws ReglaNegocioException {
        Bicicleta bici = gestorBicicletas.buscar(codigoBici);
        ArrayList<ReporteFalla> lista = new ArrayList<>();
        for (ReporteFalla r : reportes) {
            if (r.getBicicleta() == bici) {
                lista.add(r);
            }
        }
        return lista;
    }

    public ArrayList<ReporteFalla> listarAbiertos() {
        ArrayList<ReporteFalla> lista = new ArrayList<>();
        for (ReporteFalla r : reportes) {
            if (!r.isResuelto()) {
                lista.add(r);
            }
        }
        return lista;
    }

    public ArrayList<ReporteFalla> listarReportes() {
        return new ArrayList<>(reportes);
    }

    // ---------------- RF-4.2 ----------------

    /** índice = máximo(0, 100 - 0.04 x km desde servicio - penalización por fallas abiertas). */
    public double calcularIndiceCondicion(Bicicleta bici) {
        int penalizacion = 0;
        for (ReporteFalla r : reportes) {
            if (r.getBicicleta() == bici && !r.isResuelto()) {
                penalizacion += r.getSeveridad().getPenalizacion();
            }
        }
        return Math.max(0, 100 - FACTOR_KM * bici.getKmDesdeServicio() - penalizacion);
    }

    public double calcularIndiceCondicion(String codigoBici) throws ReglaNegocioException {
        return calcularIndiceCondicion(gestorBicicletas.buscar(codigoBici));
    }

    public String recomendar(Bicicleta bici) {
        double indice = calcularIndiceCondicion(bici);
        if (tieneFallaCriticaAbierta(bici)) {
            return "BLOQUEADA: falla crítica abierta, no apta para préstamo.";
        }
        if (indice < umbralPreventivo) {
            return "REVISIÓN PREVENTIVA recomendada (índice bajo el umbral de " + umbralPreventivo + ").";
        }
        return "En buen estado.";
    }

    /** Bicicletas cuyo índice está bajo el umbral preventivo. */
    public ArrayList<Bicicleta> listarRequierenRevision() {
        ArrayList<Bicicleta> lista = new ArrayList<>();
        for (Bicicleta b : gestorBicicletas.listar()) {
            if (calcularIndiceCondicion(b) < umbralPreventivo) {
                lista.add(b);
            }
        }
        return lista;
    }

    public boolean tieneFallaCriticaAbierta(Bicicleta bici) {
        for (ReporteFalla r : reportes) {
            if (r.getBicicleta() == bici && !r.isResuelto() && r.getSeveridad() == Severidad.CRITICA) {
                return true;
            }
        }
        return false;
    }

    public void configurarUmbralPreventivo(double umbral) throws ReglaNegocioException {
        if (umbral <= 0 || umbral > 100) {
            throw new ReglaNegocioException("El umbral preventivo debe estar entre 1 y 100.");
        }
        this.umbralPreventivo = umbral;
    }

    public double getUmbralPreventivo() {
        return umbralPreventivo;
    }
}
