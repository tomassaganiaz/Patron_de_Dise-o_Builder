package singleton;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Eslabón de la cadena que persiste el mensaje en el archivo de auditoría.
 * Responsabilidad única: solo escribe en archivo (SRP).
 * Usa try-with-resources para garantizar el cierre del recurso.
 */
public class FileLogHandler extends LogHandler {
    private static final String ARCHIVO_LOG = "auditoria.log";

    @Override
    protected void doLog(String mensaje) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ARCHIVO_LOG, true))) {
            writer.println(mensaje);
        }
    }
}
