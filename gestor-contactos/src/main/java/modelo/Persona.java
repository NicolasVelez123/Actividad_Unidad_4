package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase Persona - Modelo de datos para contactos
 * Incluye timestamp de creación y modificación para auditoría
 */
public class Persona {
    private String nombre;
    private String telefono;
    private String email;
    private String categoria;
    private boolean favorito;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;

    public Persona(String nombre, String telefono, String email,
                   String categoria, boolean favorito) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.categoria = categoria;
        this.favorito = favorito;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaModificacion = LocalDateTime.now();
    }

    // Getters
    public String getNombre()              { return nombre; }
    public String getTelefono()            { return telefono; }
    public String getEmail()               { return email; }
    public String getCategoria()           { return categoria; }
    public boolean isFavorito()            { return favorito; }
    public LocalDateTime getFechaCreacion()        { return fechaCreacion; }
    public LocalDateTime getFechaModificacion()    { return fechaModificacion; }

    // Setters (necesarios para modificar)
    public void setNombre(String nombre) {
        this.nombre = nombre;
        this.fechaModificacion = LocalDateTime.now();
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
        this.fechaModificacion = LocalDateTime.now();
    }
    
    public void setEmail(String email) {
        this.email = email;
        this.fechaModificacion = LocalDateTime.now();
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
        this.fechaModificacion = LocalDateTime.now();
    }
    
    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
        this.fechaModificacion = LocalDateTime.now();
    }

    public String formatoLista() {
        return nombre + " | " + telefono + " | " + email;
    }

    @Override
    public String toString() { 
        return nombre; 
    }
}