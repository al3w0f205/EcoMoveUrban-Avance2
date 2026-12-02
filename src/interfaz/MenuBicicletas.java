package interfaz;

import modelo.Bicicleta;
import modelo.BicicletaElectrica;
import modelo.EstadoBicicleta;
import negocio.GestorBicicletas;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 2 - Gestión de Bicicletas y Autonomía Simulada. */
public class MenuBicicletas extends MenuBase {

    public MenuBicicletas(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 2 - Bicicletas y Autonomía";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Registrar bicicleta convencional",
            "Registrar bicicleta eléctrica",
            "Listar todas las bicicletas",
            "Filtrar por estado",
            "Filtrar por tipo",
            "Actualizar modelo, kilometraje y autonomía",
            "Eliminar bicicleta",
            "Estimar autonomía de eléctrica (RF-2.2)",
            "Recargar batería",
            "Ver eléctricas con batería baja"
        };
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorBicicletas g = sistema.getBicicletas();
        switch (opcion) {
            case 1 -> {
                String codigo = consola.leerTexto("Código (BC-###)");
                String modelo = consola.leerTexto("Marca / modelo");
                double km = consola.leerDecimal("Kilometraje inicial", 0, 100000);
                String est = consola.leerTexto("Estación de asignación");
                consola.exito("Registrada: " + g.registrarConvencional(codigo, modelo, km, est));
            }
            case 2 -> {
                String codigo = consola.leerTexto("Código (BE-###)");
                String modelo = consola.leerTexto("Marca / modelo");
                double km = consola.leerDecimal("Kilometraje inicial", 0, 100000);
                String est = consola.leerTexto("Estación de asignación");
                double bateria = consola.leerDecimal("Batería inicial %", 0, 100);
                double autonomia = consola.leerDecimal("Autonomía nominal km", 1, 200);
                consola.exito("Registrada: " + g.registrarElectrica(codigo, modelo, km, est, bateria, autonomia));
            }
            case 3 -> consola.listar("Flota completa", g.listar());
            case 4 -> {
                EstadoBicicleta[] estados = EstadoBicicleta.values();
                for (int i = 0; i < estados.length; i++) {
                    System.out.printf("  %d. %s%n", i + 1, estados[i]);
                }
                EstadoBicicleta e = estados[consola.leerEntero("Estado", 1, estados.length) - 1];
                consola.listar("Bicicletas en estado " + e, g.listarPorEstado(e));
            }
            case 5 -> {
                boolean electricas = consola.leerEntero("1 = Convencionales, 2 = Eléctricas", 1, 2) == 2;
                consola.listar(electricas ? "Eléctricas" : "Convencionales", g.listarPorTipo(electricas));
            }
            case 6 -> {
                Bicicleta b = g.buscar(consola.leerTexto("Código de bicicleta"));
                g.actualizarModelo(b.getCodigo(), consola.leerTextoOpcional("Nuevo modelo", b.getModelo()));
                g.actualizarKilometraje(b.getCodigo(), consola.leerDecimal(
                        "Kilometraje total (actual " + b.getKilometraje() + ")", 0, 100000));
                if (b instanceof BicicletaElectrica e) {
                    g.actualizarAutonomiaNominal(b.getCodigo(), consola.leerDecimal(
                            "Autonomía nominal km (actual " + e.getAutonomiaNominalKm() + ")", 1, 200));
                }
                consola.exito("Actualizada: " + b);
            }
            case 7 -> {
                Bicicleta b = g.buscar(consola.leerTexto("Código de bicicleta"));
                if (consola.confirmar("¿Eliminar la bicicleta " + b.getCodigo() + "?")) {
                    g.eliminar(b.getCodigo());
                    consola.exito("Bicicleta eliminada.");
                }
            }
            case 8 -> {
                BicicletaElectrica e = g.buscarElectrica(consola.leerTexto("Código de bicicleta eléctrica"));
                consola.info(String.format("Autonomía nominal: %.1f km | Batería: %.0f %%",
                        e.getAutonomiaNominalKm(), e.getBateria()));
                consola.info(String.format("Autonomía restante = %.1f x %.0f / 100 = %.1f km",
                        e.getAutonomiaNominalKm(), e.getBateria(), g.estimarAutonomia(e.getCodigo())));
                if (e.tieneBateriaSuficiente()) {
                    consola.exito("Apta para préstamo por batería.");
                } else {
                    consola.error("Batería igual o menor a " + (int) BicicletaElectrica.UMBRAL_BATERIA_MINIMA
                            + " %: préstamos bloqueados, requiere recarga.");
                }
            }
            case 9 -> {
                String codigo = consola.leerTexto("Código de bicicleta eléctrica");
                g.actualizarBateria(codigo, consola.leerDecimal("Nuevo nivel de batería %", 0, 100));
                consola.exito("Batería actualizada: " + g.buscar(codigo));
            }
            case 10 -> consola.listar("Eléctricas con batería baja", g.listarBateriaBaja());
            default -> consola.error("Opción no válida.");
        }
    }
}
