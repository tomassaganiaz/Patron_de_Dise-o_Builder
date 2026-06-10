package singleton;

/**
 * Base abstracta para el Chain of Responsibility de logging.
 * Cada eslabón procesa el mensaje y lo pasa al siguiente en la cadena.
 * Si un eslabón falla, el error se captura y la cadena continúa
 * sin interrumpir el flujo (fail-safe).
 */
public abstract class LogHandler implements ILogger {
    protected LogHandler next;

    public LogHandler setNext(LogHandler next) {
        this.next = next;
        return this;
    }

    @Override
    public void log(String mensaje) {
        try {
            doLog(mensaje);
        } catch (Exception e) {
            System.err.println("[LogHandler] Error en " + getClass().getSimpleName()
                    + ": " + e.getMessage());
        }
        if (next != null) {
            next.log(mensaje);
        }
    }

    protected abstract void doLog(String mensaje) throws Exception;
}
