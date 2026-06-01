package controlador;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * MonitorConcurrencia - Registra y monitorea eventos de concurrencia
 * Mantiene historial thread-safe de todos los eventos
 */
public class MonitorConcurrencia {
    
    private final List<EventoConcurrencia> eventos = 
        Collections.synchronizedList(new ArrayList<>());
    private final List<ListenerMonitor> listeners = 
        Collections.synchronizedList(new ArrayList<>());
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    
    private long tiempoInicioAplicacion = System.currentTimeMillis();
    private long contadorThreadsCreados = 0;
    private long contadorThreadsFinalizados = 0;
    
    public interface ListenerMonitor {
        void onNuevoEvento(EventoConcurrencia evento);
        void onEstadisticasActualizadas();
    }
    
    /**
     * Registra un nuevo evento
     */
    public void registrarEvento(EventoConcurrencia evento) {
        lock.writeLock().lock();
        try {
            eventos.add(evento);
            notificarListeners(evento);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Obtiene todos los eventos registrados
     */
    public List<EventoConcurrencia> obtenerEventos() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(eventos);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Obtiene los últimos N eventos
     */
    public List<EventoConcurrencia> obtenerUltimosEventos(int n) {
        lock.readLock().lock();
        try {
            int inicio = Math.max(0, eventos.size() - n);
            return new ArrayList<>(eventos.subList(inicio, eventos.size()));
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Limpia el historial de eventos
     */
    public void limpiar() {
        lock.writeLock().lock();
        try {
            eventos.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Registra un listener
     */
    public void registrarListener(ListenerMonitor listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    /**
     * Desregistra un listener
     */
    public void desregistrarListener(ListenerMonitor listener) {
        listeners.remove(listener);
    }
    
    private void notificarListeners(EventoConcurrencia evento) {
        for (ListenerMonitor listener : listeners) {
            try {
                listener.onNuevoEvento(evento);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    //  ESTADÍSTICAS 
    
    public long obtenerTiempoTotalMs() {
        return System.currentTimeMillis() - tiempoInicioAplicacion;
    }
    
    public int obtenerTotalEventos() {
        lock.readLock().lock();
        try {
            return eventos.size();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public long obtenerDuracionPromedio() {
        lock.readLock().lock();
        try {
            if (eventos.isEmpty()) return 0;
            return (long) eventos.stream()
                .mapToLong(EventoConcurrencia::getDuracionMs)
                .average()
                .orElse(0);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public long obtenerDuracionMaxima() {
        lock.readLock().lock();
        try {
            return eventos.stream()
                .mapToLong(EventoConcurrencia::getDuracionMs)
                .max()
                .orElse(0);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public long obtenerDuracionMinima() {
        lock.readLock().lock();
        try {
            return eventos.stream()
                .filter(e -> e.getDuracionMs() > 0)
                .mapToLong(EventoConcurrencia::getDuracionMs)
                .min()
                .orElse(0);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public int obtenerEventosConError() {
        lock.readLock().lock();
        try {
            return (int) eventos.stream()
                .filter(e -> !e.isExito())
                .count();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public Map<String, Integer> obtenerEventosPorTipo() {
        lock.readLock().lock();
        try {
            Map<String, Integer> mapa = new HashMap<>();
            for (EventoConcurrencia e : eventos) {
                String tipo = e.getTipo().getDescripcion();
                mapa.put(tipo, mapa.getOrDefault(tipo, 0) + 1);
            }
            return mapa;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public Map<String, Integer> obtenerEventosPorThread() {
        lock.readLock().lock();
        try {
            Map<String, Integer> mapa = new HashMap<>();
            for (EventoConcurrencia e : eventos) {
                String thread = e.getNombreThread();
                mapa.put(thread, mapa.getOrDefault(thread, 0) + 1);
            }
            return mapa;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void incrementarThreadsCreados() {
        synchronized (this) {
            contadorThreadsCreados++;
        }
    }
    
    public void incrementarThreadsFinalizados() {
        synchronized (this) {
            contadorThreadsFinalizados++;
        }
    }
    
    public long getContadorThreadsCreados() {
        synchronized (this) {
            return contadorThreadsCreados;
        }
    }
    
    public long getContadorThreadsFinalizados() {
        synchronized (this) {
            return contadorThreadsFinalizados;
        }
    }
    
    public long getThreadsActivos() {
        synchronized (this) {
            return contadorThreadsCreados - contadorThreadsFinalizados;
        }
    }
}