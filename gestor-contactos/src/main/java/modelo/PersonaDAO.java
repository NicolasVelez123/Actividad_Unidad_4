package modelo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {
    private final String RUTA_JSON = "contactos.json";
    private final String RUTA_CSV = "contactos_exportados.csv";
    private final Gson gson;

    public PersonaDAO() {
        // Inicializamos Gson con formato "Pretty Printing" para que el archivo JSON sea legible por humanos
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Lee la lista de contactos desde un archivo estructurado JSON local
     */
    public List<Persona> leerArchivo() {
        File archivo = new File(RUTA_JSON);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(archivo)) {
            // Definimos el tipo de colección genérica para la deserialización segura de hilos
            Type tipoLista = new TypeToken<ArrayList<Persona>>(){}.getType();
            List<Persona> lista = gson.fromJson(reader, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Guarda la lista completa de contactos sobreescribiendo el archivo JSON de forma segura
     */
    public synchronized void guardarTodos(List<Persona> lista) throws IOException {
        try (Writer writer = new FileWriter(RUTA_JSON, false)) {
            gson.toJson(lista, writer);
        }
    }

    /**
     * Agrega un solo contacto de manera concurrente al almacenamiento JSON
     */
    public synchronized void escribirArchivo(Persona p) throws IOException {
        List<Persona> actuales = leerArchivo();
        actuales.add(p);
        guardarTodos(actuales);
    }

    /**
     * Exportación de la base de datos a formato estándar CSV de manera interactiva
     */
    public void exportarCSV(List<Persona> lista) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(RUTA_CSV, false))) {
            pw.println("Nombre,Telefono,Email,Categoria,Favorito");
            for (Persona p : lista) {
                // Estructuración básica sanitizando comas internas
                pw.println(String.format("%s,%s,%s,%s,%b",
                    p.getNombre().replace(",", " "),
                    p.getTelefono(),
                    p.getEmail().replace(",", " "),
                    p.getCategoria(),
                    p.isFavorito()
                ));
            }
        }
    }

    /**
     * IMPORTACIÓN PASO 3.b: Deserializa contactos desde un archivo JSON externo
     * seleccionado de manera interactiva por el usuario y los devuelve como una lista.
     */
    public List<Persona> importarJSONExterno(File archivoExterno) throws IOException {
        try (Reader reader = new FileReader(archivoExterno)) {
            Type tipoLista = new TypeToken<ArrayList<Persona>>(){}.getType();
            List<Persona> listaImportada = gson.fromJson(reader, tipoLista);
            return listaImportada != null ? listaImportada : new ArrayList<>();
        }
    }
}