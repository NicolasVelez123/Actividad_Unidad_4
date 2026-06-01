package controlador;

import java.time.LocalDateTime;

/**
 * EventoConcurrencia - Representa un registro de auditoría técnica 
 * para el monitor asíncrono del sistema.
 */
public class EventoConcurrencia {

    /**
     * Enumerado con los tipos de operaciones concurrentes que soporta el sistema
     */
    public enum TipoEvento {
        LECTURA_COMPLETA("Lectura Base de Datos / Importar JSON"),
        ESCRITURA("Inserción de Contacto"),
        MODIFICACION("Modificación de Datos"),
        ELIMINACION("Eliminado de Registro"),
        EXPORTACION("Exportación de Datos CSV");

        private final String descripcion;

        TipoEvento(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    private final TipoEvento tipo;
    private final String nombreThread;
    private final long duracionMs;
    private final boolean exito;
    private final LocalDateTime horaInicio;

    public EventoConcurrencia(TipoEvento tipo, String nombreThread, long duracionMs, boolean exito) {
        this.tipo = tipo;
        this.nombreThread = nombreThread;
        this.duracionMs = duracionMs;
        this.exito = exito;
        this.horaInicio = LocalDateTime.now();
    }

    // --- MÉTODOS GETTERS ---

    public TipoEvento getTipo() {
        return tipo;
    }

    public String getNombreThread() {
        return nombreThread;
    }

    public long getDuracionMs() {
        return duracionMs;
    }

    public boolean isExito() {
        return exito;
    }

    public LocalDateTime getHoraInicio() {
        return horaInicio;
    }
}