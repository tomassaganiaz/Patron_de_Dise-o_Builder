import builder.*;
import singleton.*;
import database.DatabaseManager;

import java.util.List;

/**
 * Clase principal del sistema bancario.
 * Demuestra la funcionalidad completa de ambos patrones:
 *
 * PARTE A - Patrón Builder + Director (GoF clásico)
 * PARTE B - Patrón Singleton + Chain of Responsibility
 * PERSISTENCIA - PostgreSQL + archivo de auditoría
 */
public class Main {
    public static void main(String[] args) {

        // ============================================================
        //  PARTE A - PATRÓN BUILDER (RF-01 a RF-07)
        // ============================================================
        System.out.println("============================================");
        System.out.println("   PARTE A - PATRÓN BUILDER");
        System.out.println("============================================\n");

        /*
         * CASO 1: Cliente Básico
         * Uso directo del Builder con fluent API.
         */
        System.out.println("--- CASO 1: Cliente Básico ---");
        CuentaBancaria cuenta1 = new CuentaBancariaBuilder("Juan Pérez", "32123456",
                        TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conTarjetaDebito(true)
                .conHomeBanking(true)
                .build();
        cuenta1.mostrarDatos();

        /*
         * CASO 2: Cliente Premium
         */
        System.out.println("--- CASO 2: Cliente Premium ---");
        CuentaBancaria cuenta2 = new CuentaBancariaBuilder("María González", "28765432",
                        TipoCuenta.CUENTA_CORRIENTE, Moneda.USD)
                .conTarjetaDebito(true)
                .conChequera(true)
                .conHomeBanking(true)
                .conLimiteExtraccion(2000000.0)
                .build();
        cuenta2.mostrarDatos();

        /*
         * DESAFÍO EXTRA: Director (GoF clásico)
         * Recibe un Builder por constructor y lo reutiliza con reiniciar().
         * Demostracion: se pasa un builder externo y el Director lo reusa.
         */
        System.out.println("\n--- DESAFÍO EXTRA: DIRECTOR (GoF clásico) ---");
        CuentaBancariaBuilder builderCompartido = new CuentaBancariaBuilder();
        Director director = new Director(builderCompartido);
        System.out.println("(Builder compartido, reiniciado en cada construccion)");

        System.out.println("--- Cuenta Básica (Director) ---");
        director.construirCuentaBasica("Carlos López", "40123456").mostrarDatos();

        System.out.println("--- Cuenta Premium (Director) ---");
        director.construirCuentaPremium("Ana Martínez", "27123456").mostrarDatos();

        System.out.println("--- Cuenta Empresarial (Director) ---");
        director.construirCuentaEmpresarial("Empresa SA", "30567890123").mostrarDatos();

        // ============================================================
        //  PARTE B - PATRÓN SINGLETON (RF-08 a RF-12)
        // ============================================================
        System.out.println("\n============================================");
        System.out.println("   PARTE B - PATRÓN SINGLETON");
        System.out.println("============================================\n");

        LoginService loginService = new LoginService();
        TransferService transferService = new TransferService();
        AccountService accountService = new AccountService();

        loginService.iniciarSesion("fede");
        transferService.transferir(50000);
        accountService.consultarSaldo();
        loginService.cerrarSesion("fede");

        // Demostración de instancia única (RF-12)
        System.out.println("\n--- DEMOSTRACIÓN DE INSTANCIA ÚNICA (RF-12) ---");
        ILogger logger1 = Logger.getInstance();
        ILogger logger2 = Logger.getInstance();
        ILogger loggerLogin = loginService.getLogger();
        ILogger loggerTransfer = transferService.getLogger();
        ILogger loggerAccount = accountService.getLogger();

        System.out.println("Logger.getInstance()         hashCode: " + logger1.hashCode());
        System.out.println("Logger.getInstance() (2da)   hashCode: " + logger2.hashCode());
        System.out.println("LoginService.getLogger()     hashCode: " + loggerLogin.hashCode());
        System.out.println("TransferService.getLogger()  hashCode: " + loggerTransfer.hashCode());
        System.out.println("AccountService.getLogger()   hashCode: " + loggerAccount.hashCode());

        boolean mismaInstancia = (logger1 == logger2) && (logger2 == loggerLogin)
                && (loggerLogin == loggerTransfer) && (loggerTransfer == loggerAccount);

        System.out.println("\n¿Todas las referencias apuntan a la misma instancia? "
                + (mismaInstancia ? "SÍ - Singleton correcto" : "NO - Error en Singleton"));

        // ============================================================
        //  PERSISTENCIA EN BASE DE DATOS
        // ============================================================
        System.out.println("\n============================================");
        System.out.println("   PERSISTENCIA EN BASE DE DATOS");
        System.out.println("============================================\n");

        DatabaseManager db = DatabaseManager.getInstance();

        System.out.println("Persistiendo cuentas en la base de datos...");
        boolean ok1 = db.insertarCuenta(cuenta1);
        boolean ok2 = db.insertarCuenta(cuenta2);
        System.out.println("Cuenta Juan Pérez: " + (ok1 ? "ok" : "fallo (BD no disponible)"));
        System.out.println("Cuenta María González: " + (ok2 ? "ok" : "fallo (BD no disponible)"));

        System.out.println("\nUltimos registros de auditoria desde la BD:");
        List<String> logs = db.obtenerLogs();
        if (logs.isEmpty()) {
            System.out.println("(No hay logs en la BD o la BD no esta disponible)");
        } else {
            for (String log : logs) {
                System.out.println(log);
            }
        }
    }
}
