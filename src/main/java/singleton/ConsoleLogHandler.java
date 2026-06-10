package singleton;

/**
 * Eslabón de la cadena que escribe el mensaje en la salida estándar (consola).
 * Responsabilidad única: solo imprime en consola (SRP).
 */
public class ConsoleLogHandler extends LogHandler {
    @Override
    protected void doLog(String mensaje) {
        System.out.println(mensaje);
    }
}
