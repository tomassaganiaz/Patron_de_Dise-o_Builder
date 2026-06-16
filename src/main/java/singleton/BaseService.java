package singleton;

/**
 * Clase base abstracta para los servicios del sistema bancario.
 * Centraliza la obtención del Logger Singleton, eliminando la duplicación
 * de código en LoginService, TransferService y AccountService.
 *
 * Los servicios concretos solo implementan su lógica de negocio específica.
 */
public abstract class BaseService {
    protected final ILogger logger;

    protected BaseService() {
        this.logger = Logger.getInstance();
    }

    public ILogger getLogger() {
        return logger;
    }
}
