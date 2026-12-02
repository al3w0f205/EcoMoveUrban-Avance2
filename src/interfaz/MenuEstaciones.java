package interfaz;

import modelo.Estacion;
import negocio.GestorEstaciones;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 1 - Gestión de Estaciones. */
public class MenuEstaciones extends MenuBase {

    public MenuEstaciones(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 1 - Gestión de Estaciones";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Registrar estación",
            "Listar estaciones con ocupación y clasificación",
            "Consultar estación y sus bicicletas",
            "Actualizar estación",
            "Eliminar estación",
            "Ver alertas de déficit / saturación (RF-1.2)",
            "Configurar umbrales de clasificación"
        };
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorEstaciones g = sistema.getEstaciones();
        switch (opcion) {
            case 1 -> {
                String codigo = consola.leerTexto("Código (ej. E06)");
                String nombre = consola.leerTexto("Nombre");
                String sector = consola.leerTexto("Sector");
                int capacidad = consola.leerEntero("Capacidad", 1, 100);
                consola.exito("Estación registrada: " + g.registrar(codigo, nombre, sector, capacidad));
            }
            case 2 -> {
                System.out.printf("%n  Umbrales: déficit < %.0f %% | saturación > %.0f %%%n",
                        g.getUmbralDeficit(), g.getUmbralSaturacion());
                System.out.println("  CÓDIGO NOMBRE                   SECTOR           OCUPACIÓN        ESTADO");
                for (Estacion e : g.listar()) {
                    System.out.println("  " + e + "  " + g.clasificar(e));
                }
            }
            case 3 -> {
                Estacion e = g.buscar(consola.leerTexto("Código de estación"));
                consola.info(e + "  " + g.clasificar(e));
                consola.info("Espacios libres: " + e.getEspaciosLibres()
                        + " | Bicicletas prestables: " + e.getBicicletasPrestables().size());
                consola.listar("Bicicletas en la estación", e.getBicicletas());
            }
            case 4 -> {
                Estacion e = g.buscar(consola.leerTexto("Código de estación"));
                String nombre = consola.leerTextoOpcional("Nuevo nombre", e.getNombre());
                String sector = consola.leerTextoOpcional("Nuevo sector", e.getSector());
                int capacidad = consola.leerEntero("Nueva capacidad (actual " + e.getCapacidad() + ")", 1, 100);
                g.actualizar(e.getCodigo(), nombre, sector, capacidad);
                consola.exito("Estación actualizada: " + e);
            }
            case 5 -> {
                String codigo = consola.leerTexto("Código de estación");
                Estacion e = g.buscar(codigo);
                if (consola.confirmar("¿Eliminar la estación " + e.getNombre() + "?")) {
                    g.eliminar(codigo);
                    consola.exito("Estación eliminada.");
                }
            }
            case 6 -> consola.listar("Alertas de estaciones", g.generarAlertas());
            case 7 -> {
                double deficit = consola.leerDecimal("Umbral de déficit %", 0, 99);
                double saturacion = consola.leerDecimal("Umbral de saturación %", 1, 100);
                g.configurarUmbrales(deficit, saturacion);
                consola.exito("Umbrales actualizados.");
            }
            default -> consola.error("Opción no válida.");
        }
    }
}
