package singleton;

import database.DatabaseManager;

/**
 * Eslabón de la cadena que persiste el mensaje en la base de datos PostgreSQL.
 * Responsabilidad única: solo persiste en BD (SRP).
 *
 * No depende de Logger, por lo que no hay riesgo de dependencia circular.
 * Si la BD no está disponible, falla silenciosamente y la cadena continúa.
 */
public class DatabaseLogHandler extends LogHandler {
    @Override
    protected void doLog(String mensaje) {
        DatabaseManager db = DatabaseManager.getInstance();
        db.insertarLog("INFO", mensaje);
    }
}
