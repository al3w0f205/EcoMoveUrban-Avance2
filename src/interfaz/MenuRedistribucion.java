package interfaz;

import java.util.ArrayList;
import modelo.Furgoneta;
import modelo.OrdenTraslado;
import negocio.GestorRedistribucion;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 5 - Redistribución Simulada. */
public class MenuRedistribucion extends MenuBase {

    public MenuRedistribucion(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 5 - Redistribución Simulada";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Registrar furgoneta",
            "Listar furgonetas",
            "Actualizar capacidad de furgoneta",
            "Eliminar furgoneta",
            "Crear orden de traslado manual (RF-5.1)",
            "Generar recomendaciones automáticas (RF-5.2)",
            "Listar órdenes",
            "Ejecutar orden",
            "Cancelar orden"
        };
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorRedistribucion g = sistema.getRedistribucion();
        switch (opcion) {
            case 1 -> {
                String placa = consola.leerTexto("Placa (ABC-1234)");
                int capacidad = consola.leerEntero("Capacidad de carga", 1, 40);
                consola.exito("Furgoneta registrada: " + g.registrarFurgoneta(placa, capacidad));
            }
            case 2 -> consola.listar("Furgonetas", g.listarFurgonetas());
            case 3 -> {
                Furgoneta f = g.buscarFurgoneta(consola.leerTexto("Placa"));
                g.actualizarCapacidadFurgoneta(f.getPlaca(), consola.leerEntero("Nueva capacidad", 1, 40));
                consola.exito("Actualizada: " + f);
            }
            case 4 -> {
                Furgoneta f = g.buscarFurgoneta(consola.leerTexto("Placa"));
                if (consola.confirmar("¿Eliminar la furgoneta " + f.getPlaca() + "?")) {
                    g.eliminarFurgoneta(f.getPlaca());
                    consola.exito("Furgoneta eliminada.");
                }
            }
            case 5 -> {
                String origen = consola.leerTexto("Estación origen");
                String destino = consola.leerTexto("Estación destino");
                int cantidad = consola.leerEntero("Cantidad de bicicletas", 1, 40);
                String placa = consola.leerTexto("Placa de la furgoneta");
                consola.exito("Orden creada: " + g.crearOrden(origen, destino, cantidad, placa));
            }
            case 6 -> {
                ArrayList<OrdenTraslado> sugerencias = g.generarRecomendaciones();
                consola.listar("Traslados sugeridos (objetivo 50 % de ocupación)", sugerencias);
                if (!sugerencias.isEmpty() && consola.confirmar("¿Convertir las sugerencias en órdenes pendientes?")) {
                    for (OrdenTraslado s : sugerencias) {
                        try {
                            consola.exito("Orden creada: " + g.confirmarSugerencia(s));
                        } catch (ReglaNegocioException e) {
                            consola.error("Sugerencia " + s.getOrigen().getCodigo() + " -> "
                                    + s.getDestino().getCodigo() + " no creada: " + e.getMessage());
                        }
                    }
                }
            }
            case 7 -> consola.listar("Órdenes de traslado", g.listarOrdenes());
            case 8 -> {
                consola.listar("Órdenes pendientes", g.listarPendientes());
                String codigo = consola.leerTexto("Código de orden");
                g.ejecutarOrden(codigo);
                OrdenTraslado o = g.buscarOrden(codigo);
                consola.exito("Orden ejecutada. " + o.getOrigen() + " | " + o.getDestino());
            }
            case 9 -> {
                String codigo = consola.leerTexto("Código de orden");
                g.cancelarOrden(codigo);
                consola.exito("Orden cancelada y furgoneta liberada.");
            }
            default -> consola.error("Opción no válida.");
        }
    }
}
