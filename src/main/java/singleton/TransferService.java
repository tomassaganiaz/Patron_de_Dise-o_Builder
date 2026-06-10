package singleton;

public class TransferService extends BaseService {

    public void transferir(double monto) {
        logger.log("Transferencia realizada por $" + String.format("%,.0f", monto));
    }
}
