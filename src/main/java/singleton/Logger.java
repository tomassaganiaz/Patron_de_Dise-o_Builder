package singleton;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logger del sistema bancario (Singleton + Chain of Responsibility).
 *
 * SINGLETON: garantiza una única instancia (eager initialization, thread-safe).
 * CHAIN OF RESPONSIBILITY: delega el procesamiento del mensaje a una cadena
 * de handlers especializados (ConsoleLogHandler → FileLogHandler → DatabaseLogHandler),
 * cada uno con una única responsabilidad (SRP).
 *
 * Para agregar un nuevo medio de persistencia (ej: Elasticsearch, Telegram, etc.)
 * solo hay que crear un nuevo handler e insertarlo en la cadena — sin tocar Logger.
 */
public class Logger implements ILogger {

    private static final Logger instancia = new Logger();
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LogHandler cadena;

    /**
     * Constructor privado (Singleton).
     * Construye la cadena de responsabilidad: Console → File → Database
     */
    private Logger() {
        this.cadena = new ConsoleLogHandler();
        cadena.setNext(new FileLogHandler())
              .setNext(new DatabaseLogHandler());
    }

    public static Logger getInstance() {
        return instancia;
    }

    /**
     * Formatea el mensaje con timestamp y lo pasa por la cadena de handlers.
     */
    @Override
    public void log(String mensaje) {
        String timestamp = LocalDateTime.now().format(FORMATO_FECHA);
        String linea = String.format("[%s] [INFO] %s", timestamp, mensaje);
        cadena.log(linea);
    }
}
