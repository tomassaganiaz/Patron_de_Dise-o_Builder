package builder;

/**
 * Director del patrón Builder (GoF clásico).
 * Recibe un Builder por constructor y lo reutiliza para construir
 * configuraciones predefinidas de cuentas bancarias.
 *
 * El cliente puede pasar diferentes Builders (ej: para pruebas, para
 * producción) sin modificar el Director (OCP).
 */
public class Director {

    private final CuentaBancariaBuilder builder;

    /**
     * Constructor que recibe un Builder externo (GoF clásico).
     * Permite inyectar un Builder mockeado o personalizado.
     */
    public Director(CuentaBancariaBuilder builder) {
        this.builder = builder;
    }

    /**
     * Constructor sin parámetros. Crea su propio Builder internamente.
     */
    public Director() {
        this.builder = new CuentaBancariaBuilder();
    }

    public CuentaBancaria construirCuentaBasica(String titular, String dni) {
        return builder.reiniciar(titular, dni, TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conTarjetaDebito(true)
                .conHomeBanking(true)
                .build();
    }

    public CuentaBancaria construirCuentaPremium(String titular, String dni) {
        return builder.reiniciar(titular, dni, TipoCuenta.CUENTA_CORRIENTE, Moneda.USD)
                .conTarjetaDebito(true)
                .conChequera(true)
                .conHomeBanking(true)
                .conLimiteExtraccion(2000000.0)
                .build();
    }

    public CuentaBancaria construirCuentaEmpresarial(String titular, String dni) {
        return builder.reiniciar(titular, dni, TipoCuenta.CUENTA_CORRIENTE, Moneda.ARS)
                .conTarjetaDebito(true)
                .conChequera(true)
                .conHomeBanking(true)
                .conLimiteExtraccion(5000000.0)
                .build();
    }
}
