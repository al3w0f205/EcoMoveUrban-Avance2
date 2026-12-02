package modelo;

/** Bicicleta mecánica sin batería. */
public class BicicletaConvencional extends Bicicleta {

    public BicicletaConvencional(String codigo, String modelo, double kilometrajeInicial) {
        super(codigo, modelo, kilometrajeInicial);
    }

    @Override
    public String getTipo() {
        return "Convencional";
    }
}
