package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor de base de datos PostgreSQL. Implementa Singleton para mantener
 * una única conexión durante toda la ejecución.
 *
 * Encapsula toda la lógica de persistencia (SRP) y permite que
 * el Logger persista eventos en la base de datos además del archivo de texto.
 */
public class DatabaseManager {

    private static volatile DatabaseManager instancia;
    private Connection conexion;

    // Configuración obtenida de variables de entorno (docker-compose las define)
    private static final String DB_URL = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/bancodb");
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "bancouser");
    private static final String DB_PASS = System.getenv().getOrDefault("DB_PASS", "bancopass");

    private DatabaseManager() {
        inicializarBaseDeDatos();
    }

    /**
     * Retorna la única instancia de DatabaseManager (double-checked locking).
     */
    public static DatabaseManager getInstance() {
        if (instancia == null) {
            synchronized (DatabaseManager.class) {
                if (instancia == null) {
                    instancia = new DatabaseManager();
                }
            }
        }
        return instancia;
    }

    /**
     * Inicializa la conexión a PostgreSQL y crea las tablas si no existen.
     * La sincronización evita problemas de concurrencia en el arranque.
     */
    private synchronized void inicializarBaseDeDatos() {
        try {
            Class.forName("org.postgresql.Driver");
            this.conexion = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            crearTablas();
            System.out.println("[DB] Conexión a PostgreSQL establecida correctamente.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Driver PostgreSQL no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] No se pudo conectar a PostgreSQL: " + e.getMessage());
            System.err.println("[DB] La aplicación continuará sin persistencia en base de datos.");
        }
    }

    /**
     * Crea las tablas de la base de datos si no existen (idempotente).
     * Separar la creación del esquema permite ejecutarlo al arrancar
     * sin necesidad de scripts SQL externos.
     */
    private void crearTablas() throws SQLException {
        String sqlCuentas = "CREATE TABLE IF NOT EXISTS cuentas ("
                + "id SERIAL PRIMARY KEY, "
                + "titular VARCHAR(255) NOT NULL, "
                + "dni VARCHAR(20) NOT NULL, "
                + "tipo_cuenta VARCHAR(50) NOT NULL, "
                + "moneda VARCHAR(10) NOT NULL, "
                + "tarjeta_debito BOOLEAN DEFAULT FALSE, "
                + "chequera BOOLEAN DEFAULT FALSE, "
                + "home_banking BOOLEAN DEFAULT FALSE, "
                + "limite_extraccion DECIMAL(15,2) DEFAULT 100000.00, "
                + "fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        String sqlLogs = "CREATE TABLE IF NOT EXISTS logs_auditoria ("
                + "id SERIAL PRIMARY KEY, "
                + "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "nivel VARCHAR(10) DEFAULT 'INFO', "
                + "mensaje TEXT NOT NULL"
                + ")";

        try (Statement stmt = conexion.createStatement()) {
            stmt.execute(sqlCuentas);
            stmt.execute(sqlLogs);
        }
    }

    /**
     * Inserta un registro de log en la tabla logs_auditoria.
     * Usa PreparedStatement para prevenir inyección SQL.
     *
     * @param nivel   Nivel del log (INFO, WARN, ERROR)
     * @param mensaje Mensaje descriptivo del evento
     */
    public void insertarLog(String nivel, String mensaje) {
        if (!conexionDisponible()) return;

        String sql = "INSERT INTO logs_auditoria (nivel, mensaje) VALUES (?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, nivel);
            pstmt.setString(2, mensaje);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Error al insertar log: " + e.getMessage());
        }
    }

    /**
     * Persiste una cuenta bancaria en la tabla cuentas.
     *
     * @param cuenta Objeto CuentaBancaria a persistir
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insertarCuenta(builder.CuentaBancaria cuenta) {
        if (!conexionDisponible()) return false;

        String sql = "INSERT INTO cuentas (titular, dni, tipo_cuenta, moneda, "
                + "tarjeta_debito, chequera, home_banking, limite_extraccion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, cuenta.getTitular());
            pstmt.setString(2, cuenta.getDni());
            pstmt.setString(3, cuenta.getTipoCuenta().name());
            pstmt.setString(4, cuenta.getMoneda().name());
            pstmt.setBoolean(5, cuenta.isTarjetaDebito());
            pstmt.setBoolean(6, cuenta.isChequera());
            pstmt.setBoolean(7, cuenta.isHomeBanking());
            pstmt.setDouble(8, cuenta.getLimiteExtraccion());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[DB] Error al insertar cuenta: " + e.getMessage());
            return false;
        }
    }

    /**
     * Recupera todos los logs de auditoría ordenados por fecha descendente.
     */
    public List<String> obtenerLogs() {
        List<String> logs = new ArrayList<>();
        if (!conexionDisponible()) return logs;

        String sql = "SELECT * FROM logs_auditoria ORDER BY timestamp DESC LIMIT 10";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String linea = String.format("[%s] [%s] %s",
                        rs.getTimestamp("timestamp"),
                        rs.getString("nivel"),
                        rs.getString("mensaje"));
                logs.add(linea);
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error al obtener logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Verifica si la conexión a la base de datos está activa y disponible.
     */
    private boolean conexionDisponible() {
        try {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
