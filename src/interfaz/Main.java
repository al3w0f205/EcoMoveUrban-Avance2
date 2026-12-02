package interfaz;

import java.util.Scanner;
import negocio.DatosIniciales;
import negocio.Persistencia;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/**
 * Punto de entrada de EcoMove Urban (versión consola). Carga los datos
 * guardados (o un escenario de demostración) y muestra el menú principal.
 */
public class Main {

    private final Consola consola;
    private final Persistencia persistencia;
    private SistemaEcoMove sistema;
    private MenuBase[] menus;

    public Main(Consola consola, Persistencia persistencia) {
        this.consola = consola;
        this.persistencia = persistencia;
    }

    public static void main(String[] args) {
        Main app = new Main(new Consola(new Scanner(System.in)),
                new Persistencia(Persistencia.ARCHIVO_POR_DEFECTO));
        boolean forzarDemo = args.length > 0 && args[0].equalsIgnoreCase("--demo");
        app.iniciar(forzarDemo);
        app.ejecutar();
    }

    private void iniciar(boolean forzarDemo) {
        SistemaEcoMove cargado = null;
        if (!forzarDemo && persistencia.existeArchivo()) {
            try {
                cargado = persistencia.cargar();
                consola.exito("Datos cargados desde " + persistencia.getRuta());
            } catch (ReglaNegocioException e) {
                consola.error(e.getMessage() + " Se usará el escenario de demostración.");
            }
        }
        if (cargado == null) {
            consola.info("Escenario de demostración cargado (5 estaciones, 20 bicicletas, 4 usuarios).");
            cargado = DatosIniciales.crearEscenarioDemo();
        }
        usar(cargado);
    }

    /** Asocia un sistema y reconstruye los menús de cada módulo. */
    private void usar(SistemaEcoMove nuevo) {
        this.sistema = nuevo;
        this.menus = new MenuBase[] {
            new MenuEstaciones(sistema, consola),
            new MenuBicicletas(sistema, consola),
            new MenuPrestamos(sistema, consola),
            new MenuMantenimiento(sistema, consola),
            new MenuRedistribucion(sistema, consola),
            new MenuEstadisticas(sistema, consola)
        };
    }

    private void ejecutar() {
        while (true) {
            consola.titulo("EcoMove Urban - Bicicletas compartidas (Quito, simulación)");
            System.out.println("  1. Gestión de Estaciones            (M1 - Figueroa Vásquez, Miguel)");
            System.out.println("  2. Bicicletas y Autonomía           (M2 - Herrera Cujano, Darikson)");
            System.out.println("  3. Usuarios, Préstamos y Viajes     (M3 - Lema Tapia, Victoria)");
            System.out.println("  4. Mantenimiento Preventivo         (M4 - Llerena Viracocha, Alex)");
            System.out.println("  5. Redistribución Simulada          (M5 - Rosario Rodríguez, María)");
            System.out.println("  6. Estadísticas y Alertas           (M6 - Ye Cao, Félix)");
            System.out.println("  7. Guardar datos");
            System.out.println("  8. Reiniciar con datos de demostración");
            System.out.println("  0. Guardar y salir");
            int opcion = consola.leerEntero("Opción", 0, 8);
            switch (opcion) {
                case 0 -> {
                    guardar();
                    consola.info("Hasta pronto.");
                    return;
                }
                case 7 -> guardar();
                case 8 -> {
                    if (consola.confirmar("Se perderán los cambios no guardados. ¿Continuar?")) {
                        usar(DatosIniciales.crearEscenarioDemo());
                        consola.exito("Escenario de demostración restablecido.");
                    }
                }
                default -> menus[opcion - 1].mostrar();
            }
        }
    }

    private void guardar() {
        try {
            persistencia.guardar(sistema);
            consola.exito("Datos guardados en " + persistencia.getRuta());
        } catch (ReglaNegocioException e) {
            consola.error(e.getMessage());
        }
    }
}
