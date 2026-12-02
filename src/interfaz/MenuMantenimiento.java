package interfaz;

import java.time.LocalDate;
import modelo.Bicicleta;
import modelo.ReporteFalla;
import modelo.Severidad;
import negocio.GestorMantenimiento;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 4 - Mantenimiento Preventivo. */
public class MenuMantenimiento extends MenuBase {

    public MenuMantenimiento(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 4 - Mantenimiento Preventivo";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Registrar falla (RF-4.1)",
            "Registrar reparación",
            "Ver reportes abiertos",
            "Historial de una bicicleta",
            "Evaluar índice de condición (RF-4.2)",
            "Evaluar toda la flota",
            "Registrar servicio preventivo (reinicia km)",
            "Configurar umbral preventivo"
        };
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorMantenimiento g = sistema.getMantenimiento();
        switch (opcion) {
            case 1 -> {
                String bici = consola.leerTexto("Código de bicicleta");
                sistema.getBicicletas().buscar(bici);
                LocalDate fecha = consola.leerFecha("Fecha del reporte");
                String componente = consola.leerTexto("Componente afectado");
                Severidad[] niveles = Severidad.values();
                for (int i = 0; i < niveles.length; i++) {
                    System.out.printf("  %d. %s%n", i + 1, niveles[i]);
                }
                Severidad sev = niveles[consola.leerEntero("Severidad", 1, niveles.length) - 1];
                String descripcion = consola.leerTexto("Descripción");
                ReporteFalla r = g.registrarFalla(bici, fecha, componente, sev, descripcion);
                consola.exito("Reporte registrado: " + r);
                if (sev == Severidad.CRITICA) {
                    consola.info("Falla crítica: la bicicleta quedó BLOQUEADA en Mantenimiento.");
                }
            }
            case 2 -> {
                consola.listar("Reportes abiertos", g.listarAbiertos());
                String codigo = consola.leerTexto("Código del reporte");
                String detalle = consola.leerTexto("Detalle de la reparación");
                LocalDate fecha = consola.leerFecha("Fecha de reparación");
                ReporteFalla r = g.registrarReparacion(codigo, detalle, fecha);
                consola.exito("Reparación registrada. Estado de " + r.getBicicleta().getCodigo()
                        + ": " + r.getBicicleta().getEstado());
            }
            case 3 -> consola.listar("Reportes abiertos", g.listarAbiertos());
            case 4 -> {
                String bici = consola.leerTexto("Código de bicicleta");
                consola.listar("Historial de " + bici.toUpperCase(), g.historial(bici));
            }
            case 5 -> {
                Bicicleta b = sistema.getBicicletas().buscar(consola.leerTexto("Código de bicicleta"));
                int penalizacion = 0;
                for (ReporteFalla r : g.historial(b.getCodigo())) {
                    if (!r.isResuelto()) {
                        penalizacion += r.getSeveridad().getPenalizacion();
                    }
                }
                consola.info(String.format("Índice = máx(0, 100 - %.2f x %.1f km - %d) = %.1f",
                        GestorMantenimiento.FACTOR_KM, b.getKmDesdeServicio(), penalizacion,
                        g.calcularIndiceCondicion(b)));
                consola.info("Recomendación: " + g.recomendar(b));
            }
            case 6 -> {
                System.out.println();
                for (Bicicleta b : sistema.getBicicletas().listar()) {
                    System.out.printf("  %-7s índice %5.1f  %s%n", b.getCodigo(),
                            g.calcularIndiceCondicion(b), g.recomendar(b));
                }
            }
            case 7 -> {
                String bici = consola.leerTexto("Código de bicicleta");
                g.registrarServicioPreventivo(bici);
                consola.exito("Servicio registrado. Nuevo índice: "
                        + String.format("%.1f", g.calcularIndiceCondicion(bici)));
            }
            case 8 -> {
                g.configurarUmbralPreventivo(consola.leerDecimal("Umbral preventivo", 1, 100));
                consola.exito("Umbral actualizado.");
            }
            default -> consola.error("Opción no válida.");
        }
    }
}
