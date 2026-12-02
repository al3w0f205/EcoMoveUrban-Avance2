package interfaz;

import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/**
 * Plantilla común de los menús de cada módulo: muestra opciones, ejecuta la
 * elegida y captura los errores de negocio para mostrarlos sin cerrar el programa.
 */
public abstract class MenuBase {

    protected final SistemaEcoMove sistema;
    protected final Consola consola;

    protected MenuBase(SistemaEcoMove sistema, Consola consola) {
        this.sistema = sistema;
        this.consola = consola;
    }

    protected abstract String getTitulo();

    protected abstract String[] getOpciones();

    /** Ejecuta la opción elegida (1..n). */
    protected abstract void ejecutar(int opcion) throws ReglaNegocioException;

    public void mostrar() {
        while (true) {
            consola.titulo(getTitulo());
            String[] opciones = getOpciones();
            for (int i = 0; i < opciones.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, opciones[i]);
            }
            System.out.println("  0. Volver al menú principal");
            int opcion = consola.leerEntero("Opción", 0, opciones.length);
            if (opcion == 0) {
                return;
            }
            try {
                ejecutar(opcion);
            } catch (ReglaNegocioException e) {
                consola.error(e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                consola.error(e.getMessage());
            }
            consola.pausar();
        }
    }
}
