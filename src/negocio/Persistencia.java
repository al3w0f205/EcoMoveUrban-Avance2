package negocio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Guarda y recupera todo el sistema en un archivo local (serialización Java). */
public class Persistencia {

    public static final String ARCHIVO_POR_DEFECTO = "ecomove_datos.dat";

    private final File archivo;

    public Persistencia(String ruta) {
        this.archivo = new File(ruta);
    }

    public boolean existeArchivo() {
        return archivo.isFile();
    }

    public String getRuta() {
        return archivo.getAbsolutePath();
    }

    public void guardar(SistemaEcoMove sistema) throws ReglaNegocioException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(archivo))) {
            out.writeObject(sistema);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo guardar el archivo " + archivo.getName() + ": " + e.getMessage());
        }
    }

    public SistemaEcoMove cargar() throws ReglaNegocioException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            return (SistemaEcoMove) in.readObject();
        } catch (InvalidClassException | ClassNotFoundException | ClassCastException e) {
            throw new ReglaNegocioException("El archivo de datos pertenece a otra versión del sistema.");
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo " + archivo.getName() + ": " + e.getMessage());
        }
    }
}
