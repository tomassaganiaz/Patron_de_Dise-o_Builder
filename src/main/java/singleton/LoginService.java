package singleton;

public class LoginService extends BaseService {

    public void iniciarSesion(String usuario) {
        logger.log("Usuario " + usuario + " inició sesión");
    }

    public void cerrarSesion(String usuario) {
        logger.log("Usuario " + usuario + " cerró sesión");
    }
}
