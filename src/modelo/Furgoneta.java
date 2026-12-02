package modelo;

import java.io.Serializable;

/** Vehículo que transporta bicicletas entre estaciones (redistribución). */
public class Furgoneta implements Serializable {

    private final String placa;
    private int capacidad;
    private boolean disponible;

    public Furgoneta(String placa, int capacidad) {
        if (!placaValida(placa)) {
            throw new IllegalArgumentException("La placa debe tener el formato ABC-1234.");
        }
        this.placa = placa.trim().toUpperCase();
        setCapacidad(capacidad);
        this.disponible = true;
    }

    /** Formato de placa ecuatoriana: 3 letras, guion y 3 o 4 dígitos (ej.: PBA-1234). */
    private static boolean placaValida(String placa) {
        if (placa == null) {
            return false;
        }
        String p = placa.trim().toUpperCase();
        if ((p.length() != 7 && p.length() != 8) || p.charAt(3) != '-') {
            return false;
        }
        for (int i = 0; i < p.length(); i++) {
            if (i < 3 && !Character.isLetter(p.charAt(i))) {
                return false;
            }
            if (i > 3 && !Character.isDigit(p.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public String getPlaca() {
        return placa;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        if (capacidad <= 0 || capacidad > 40) {
            throw new IllegalArgumentException("La capacidad de carga debe estar entre 1 y 40 bicicletas.");
        }
        this.capacidad = capacidad;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return String.format("%-9s capacidad: %2d  %s", placa, capacidad, disponible ? "Libre" : "Asignada");
    }
}
