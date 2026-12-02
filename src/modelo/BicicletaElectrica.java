package modelo;

/**
 * Bicicleta con asistencia eléctrica. Agrega batería y autonomía nominal
 * y especializa la regla de préstamo (RF-2.2).
 */
public class BicicletaElectrica extends Bicicleta {

    /** Con batería igual o menor a este nivel no se permite iniciar préstamos. */
    public static final double UMBRAL_BATERIA_MINIMA = 20.0;

    private double bateria;
    private double autonomiaNominalKm;

    public BicicletaElectrica(String codigo, String modelo, double kilometrajeInicial,
                              double bateria, double autonomiaNominalKm) {
        super(codigo, modelo, kilometrajeInicial);
        setBateria(bateria);
        setAutonomiaNominalKm(autonomiaNominalKm);
    }

    @Override
    public String getTipo() {
        return "Eléctrica";
    }

    /** RF-2.2: autonomía restante = autonomía nominal x batería / 100. */
    public double calcularAutonomiaRestante() {
        return autonomiaNominalKm * bateria / 100.0;
    }

    public boolean tieneBateriaSuficiente() {
        return bateria > UMBRAL_BATERIA_MINIMA;
    }

    /** Polimorfismo: además del estado, exige batería suficiente. */
    @Override
    public boolean puedePrestarse() {
        return super.puedePrestarse() && tieneBateriaSuficiente();
    }

    /** Además del kilometraje, descuenta batería proporcional a la distancia recorrida. */
    @Override
    public void registrarRecorrido(double km) {
        super.registrarRecorrido(km);
        double consumo = km / autonomiaNominalKm * 100.0;
        bateria = Math.max(0, bateria - consumo);
    }

    public double getBateria() {
        return bateria;
    }

    public void setBateria(double bateria) {
        if (bateria < 0 || bateria > 100) {
            throw new IllegalArgumentException("La batería debe estar entre 0 % y 100 %.");
        }
        this.bateria = bateria;
    }

    public double getAutonomiaNominalKm() {
        return autonomiaNominalKm;
    }

    public void setAutonomiaNominalKm(double autonomiaNominalKm) {
        if (autonomiaNominalKm <= 0 || autonomiaNominalKm > 200) {
            throw new IllegalArgumentException("La autonomía nominal debe estar entre 1 y 200 km.");
        }
        this.autonomiaNominalKm = autonomiaNominalKm;
    }

    @Override
    public String toString() {
        return super.toString() + String.format("  [bat %.0f %% | %.1f km]",
                bateria, calcularAutonomiaRestante());
    }
}
