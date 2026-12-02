package interfaz;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utilidad de entrada/salida por consola. Repite la pregunta hasta recibir
 * un dato válido, de modo que ningún menú recibe datos mal formados.
 */
public class Consola {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Scanner scanner;

    public Consola(Scanner scanner) {
        this.scanner = scanner;
    }

    public void titulo(String texto) {
        String linea = "=".repeat(Math.max(40, texto.length() + 6));
        System.out.println();
        System.out.println(linea);
        System.out.println("   " + texto.toUpperCase());
        System.out.println(linea);
    }

    public void exito(String mensaje) {
        System.out.println("  [OK] " + mensaje);
    }

    public void error(String mensaje) {
        System.out.println("  [ERROR] " + mensaje);
    }

    public void info(String mensaje) {
        System.out.println("  " + mensaje);
    }

    public void listar(String encabezado, ArrayList<?> elementos) {
        System.out.println();
        System.out.println("  " + encabezado);
        System.out.println("  " + "-".repeat(Math.max(20, encabezado.length())));
        if (elementos.isEmpty()) {
            System.out.println("  (sin registros)");
        }
        for (Object e : elementos) {
            System.out.println("  " + e);
        }
    }

    /** Lee una línea; si se cierra la entrada estándar finaliza ordenadamente. */
    private String leerLinea(String etiqueta) {
        System.out.print("  " + etiqueta + ": ");
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("  Entrada finalizada. Hasta pronto.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public String leerTexto(String etiqueta) {
        while (true) {
            String valor = leerLinea(etiqueta);
            if (!valor.isEmpty()) {
                return valor;
            }
            error("El campo \"" + etiqueta + "\" es obligatorio.");
        }
    }

    /** Devuelve el texto o el valor actual si el usuario deja el campo vacío. */
    public String leerTextoOpcional(String etiqueta, String actual) {
        String valor = leerLinea(etiqueta + " [" + actual + "]");
        return valor.isEmpty() ? actual : valor;
    }

    public int leerEntero(String etiqueta, int min, int max) {
        while (true) {
            String valor = leerLinea(etiqueta + " (" + min + "-" + max + ")");
            try {
                int n = Integer.parseInt(valor);
                if (n >= min && n <= max) {
                    return n;
                }
                error("Ingrese un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                error("\"" + valor + "\" no es un número entero válido.");
            }
        }
    }

    public double leerDecimal(String etiqueta, double min, double max) {
        while (true) {
            String valor = leerLinea(etiqueta + " (" + formato(min) + "-" + formato(max) + ")").replace(',', '.');
            try {
                double n = Double.parseDouble(valor);
                if (n >= min && n <= max && !Double.isNaN(n)) {
                    return n;
                }
                error("Ingrese un valor entre " + formato(min) + " y " + formato(max) + ".");
            } catch (NumberFormatException e) {
                error("\"" + valor + "\" no es un número válido (use punto o coma decimal).");
            }
        }
    }

    public boolean confirmar(String pregunta) {
        while (true) {
            String valor = leerLinea(pregunta + " (s/n)").toLowerCase();
            if (valor.equals("s") || valor.equals("si") || valor.equals("sí")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("no")) {
                return false;
            }
            error("Responda s o n.");
        }
    }

    /** Fecha dd/MM/yyyy; vacío = hoy. */
    public LocalDate leerFecha(String etiqueta) {
        while (true) {
            String valor = leerLinea(etiqueta + " dd/mm/aaaa [vacío = hoy]");
            if (valor.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(valor, FECHA);
            } catch (DateTimeParseException e) {
                error("Fecha inválida. Use el formato dd/mm/aaaa, por ejemplo 15/11/2026.");
            }
        }
    }

    /** Fecha opcional: vacío = null (sin filtro). */
    public LocalDate leerFechaOpcional(String etiqueta) {
        while (true) {
            String valor = leerLinea(etiqueta + " dd/mm/aaaa [vacío = sin filtro]");
            if (valor.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(valor, FECHA);
            } catch (DateTimeParseException e) {
                error("Fecha inválida. Use el formato dd/mm/aaaa.");
            }
        }
    }

    public void pausar() {
        leerLinea("Presione ENTER para continuar");
    }

    private static String formato(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
