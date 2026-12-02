package negocio;

/**
 * Excepción verificada que se lanza cuando una operación viola una regla
 * de negocio (datos duplicados, estado inválido, capacidad superada, etc.).
 */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
