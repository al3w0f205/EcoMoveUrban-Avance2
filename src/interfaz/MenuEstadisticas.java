package interfaz;

import java.util.ArrayList;
import java.time.LocalDate;
import modelo.Estacion;
import modelo.EstadoBicicleta;
import modelo.NivelAlerta;
import modelo.ReglaAlerta;
import modelo.TipoAlerta;
import modelo.Usuario;
import modelo.Viaje;
import negocio.GestorEstadisticas;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 6 - Estadísticas y Alertas del Sistema. */
public class MenuEstadisticas extends MenuBase {

    public MenuEstadisticas(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 6 - Estadísticas y Alertas";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Panel general de indicadores (RF-6.1)",
            "Perfil e historial de un usuario (RF-6.1)",
            "Estadísticas de uso de la flota (RF-6.2)",
            "Ocupación por estación (RF-6.2)",
            "Alertas operativas priorizadas (RF-6.2)",
            "Crear regla de alerta (RF-6.1)",
            "Listar reglas de alerta",
            "Actualizar regla de alerta",
            "Activar / desactivar regla",
            "Eliminar regla de alerta"
        };
    }

    private TipoAlerta elegirTipo() {
        TipoAlerta[] tipos = TipoAlerta.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("  " + (i + 1) + ". " + tipos[i]);
        }
        return tipos[consola.leerEntero("Tipo de alerta", 1, tipos.length) - 1];
    }

    private NivelAlerta elegirNivel() {
        NivelAlerta[] niveles = NivelAlerta.values();
        for (int i = 0; i < niveles.length; i++) {
            System.out.println("  " + (i + 1) + ". " + niveles[i]);
        }
        return niveles[consola.leerEntero("Nivel", 1, niveles.length) - 1];
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorEstadisticas g = sistema.getEstadisticas();
        switch (opcion) {
            case 1 -> {
                System.out.println();
                System.out.printf("  Estaciones registradas ....... %d%n", g.totalEstaciones());
                System.out.printf("  Bicicletas totales ........... %d%n", g.totalBicicletas());
                System.out.printf("    Disponibles ................ %d%n", g.contarPorEstado(EstadoBicicleta.DISPONIBLE));
                System.out.printf("    En uso ..................... %d%n", g.contarPorEstado(EstadoBicicleta.EN_USO));
                System.out.printf("    En mantenimiento ........... %d%n", g.contarPorEstado(EstadoBicicleta.MANTENIMIENTO));
                System.out.printf("  Usuarios registrados ......... %d%n", g.totalUsuarios());
                System.out.printf("  Viajes completados ........... %d%n", g.viajesFinalizados());
                System.out.printf("  Viajes en curso .............. %d%n", g.viajesEnCurso());
                System.out.printf("  Órdenes de traslado pendientes %d%n", g.ordenesPendientes());
                System.out.printf("  Alertas activas .............. %d%n", g.generarAlertasPriorizadas().size());
            }
            case 2 -> {
                Usuario u = sistema.getPrestamos().buscarUsuario(consola.leerTexto("Cédula"));
                LocalDate desde = consola.leerFechaOpcional("Desde");
                LocalDate hasta = consola.leerFechaOpcional("Hasta");
                ArrayList<Viaje> viajes = g.historialUsuario(u.getCedula(), desde, hasta);
                double[] t = g.totalizar(viajes);
                consola.info("Usuario: " + u.getNombre() + " | " + u.getCorreo()
                        + " | " + (u.isHabilitado() ? "Habilitado" : "Bloqueado"));
                consola.listar("Historial de viajes", viajes);
                consola.info(String.format("Viajes finalizados: %.0f | Minutos: %.0f | Distancia: %.1f km | Gasto: $%.2f",
                        t[0], t[1], t[2], t[3]));
            }
            case 3 -> {
                System.out.println();
                for (EstadoBicicleta e : EstadoBicicleta.values()) {
                    System.out.printf("  %-14s %3d bicicletas (%5.1f %%)%n", e,
                            g.contarPorEstado(e), g.porcentajeEstado(e));
                }
                System.out.printf("  Viajes completados: %d | Duración promedio: %.1f min%n",
                        g.viajesFinalizados(), g.duracionPromedio());
                System.out.printf("  Distancia total registrada: %.1f km | Ingresos simulados: $%.2f%n",
                        g.distanciaTotalKm(), g.ingresosSimulados());
                Estacion top = g.estacionMasDemandada();
                System.out.println("  Estación con más salidas: " + (top == null ? "(sin viajes)" : top.getNombre()));
            }
            case 4 -> {
                System.out.printf("%n  Ocupación promedio de la red: %.1f %%%n", g.ocupacionPromedio());
                for (Estacion e : sistema.getEstaciones().listar()) {
                    int barras = (int) Math.round(e.calcularOcupacion() / 5);
                    System.out.printf("  %-5s %-22s |%-20s| %5.1f %%  %s%n", e.getCodigo(), e.getNombre(),
                            "#".repeat(barras), e.calcularOcupacion(), sistema.getEstaciones().clasificar(e));
                }
            }
            case 5 -> consola.listar("Alertas (crítica > alta > media > baja)", g.generarAlertasPriorizadas());
            case 6 -> {
                String nombre = consola.leerTexto("Nombre de la regla");
                TipoAlerta tipo = elegirTipo();
                double umbral = consola.leerDecimal("Umbral (" + tipo.getUnidad() + ")", 0, 100);
                NivelAlerta nivel = elegirNivel();
                consola.exito("Regla creada: " + g.crearRegla(nombre, tipo, umbral, nivel));
            }
            case 7 -> consola.listar("Reglas de alerta", g.listarReglas());
            case 8 -> {
                ReglaAlerta r = g.buscarRegla(consola.leerTexto("Código de regla (ej. A01)"));
                consola.info("Regla actual: " + r);
                String nombre = consola.leerTextoOpcional("Nuevo nombre", r.getNombre());
                double umbral = consola.leerDecimal("Nuevo umbral (actual " + r.getUmbral() + ")", 0, 100);
                NivelAlerta nivel = elegirNivel();
                g.actualizarRegla(r.getCodigo(), nombre, umbral, nivel);
                consola.exito("Regla actualizada: " + r);
            }
            case 9 -> {
                ReglaAlerta r = g.buscarRegla(consola.leerTexto("Código de regla"));
                g.cambiarEstadoRegla(r.getCodigo(), !r.isActiva());
                consola.exito("La regla " + r.getCodigo() + " ahora está " + (r.isActiva() ? "activa." : "inactiva."));
            }
            case 10 -> {
                ReglaAlerta r = g.buscarRegla(consola.leerTexto("Código de regla"));
                if (consola.confirmar("¿Eliminar la regla " + r.getNombre() + "?")) {
                    g.eliminarRegla(r.getCodigo());
                    consola.exito("Regla eliminada.");
                }
            }
            default -> consola.error("Opción no válida.");
        }
    }
}
