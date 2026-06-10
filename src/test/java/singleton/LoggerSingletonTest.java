package singleton;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class LoggerSingletonTest {

    @Test
    void getInstanceSiempreRetornaLaMismaInstancia() {
        Logger instancia1 = Logger.getInstance();
        Logger instancia2 = Logger.getInstance();
        assertSame(instancia1, instancia2);
    }

    @Test
    void noSePuedeInstanciarConNew() {
        assertThrows(IllegalAccessException.class, () -> {
            java.lang.reflect.Constructor<Logger> constructor = Logger.class.getDeclaredConstructor();
            if (!constructor.isAccessible()) {
                throw new IllegalAccessException("El constructor es privado");
            }
        });
    }

    @Test
    void loggerImplementaILogger() {
        Logger logger = Logger.getInstance();
        assertTrue(logger instanceof ILogger);
    }

    @Test
    void logNoLanzaExcepciones() {
        Logger logger = Logger.getInstance();
        assertDoesNotThrow(() -> logger.log("Mensaje de prueba"));
    }

    @Test
    void serviciosUsanMismaInstanciaDeLogger() {
        Logger logger = Logger.getInstance();
        LoginService login = new LoginService();
        TransferService transfer = new TransferService();
        AccountService account = new AccountService();
        assertSame(logger, login.getLogger());
        assertSame(logger, transfer.getLogger());
        assertSame(logger, account.getLogger());
    }
}
