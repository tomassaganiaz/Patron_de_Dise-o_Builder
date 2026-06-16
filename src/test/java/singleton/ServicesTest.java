package singleton;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class ServicesTest {

    @Test
    void loginServiceDebeExtenderBaseService() {
        LoginService service = new LoginService();
        assertTrue(service instanceof BaseService);
    }

    @Test
    void transferServiceDebeExtenderBaseService() {
        TransferService service = new TransferService();
        assertTrue(service instanceof BaseService);
    }

    @Test
    void accountServiceDebeExtenderBaseService() {
        AccountService service = new AccountService();
        assertTrue(service instanceof BaseService);
    }

    @Test
    void iniciarSesionEscribeEnConsola() {
        PrintStream original = System.out;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bos));
        try {
            LoginService login = new LoginService();
            login.iniciarSesion("testUser");
            String salida = bos.toString();
            assertTrue(salida.contains("testUser inicio sesion") || salida.contains("testUser"));
        } finally {
            System.setOut(original);
        }
    }

    @Test
    void cerrarSesionEscribeEnConsola() {
        PrintStream original = System.out;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bos));
        try {
            LoginService login = new LoginService();
            login.cerrarSesion("testUser");
            String salida = bos.toString();
            assertTrue(salida.contains("testUser") && (salida.contains("cerro sesion") || salida.contains("cerr")));
        } finally {
            System.setOut(original);
        }
    }
}
