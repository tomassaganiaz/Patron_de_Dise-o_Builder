package singleton;

/**
 * Interfaz del Logger (Principio de Inversión de Dependencias - DIP).
 * Los servicios dependen de esta abstracción, no de la implementación concreta.
 * Permite cambiar la implementación del logger sin modificar los servicios
 * que lo utilizan (ej: consola, archivo, base de datos).
 */
public interface ILogger {
    void log(String mensaje);
}
