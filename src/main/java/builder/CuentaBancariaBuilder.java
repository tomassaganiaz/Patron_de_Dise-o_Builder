package builder;

/**
 * Builder del patrón Builder. Permite construir objetos CuentaBancaria
 * de forma legible y escalable, evitando constructores con múltiples parámetros (RF-06).
 *
 * Ventajas sobre un constructor tradicional:
 * - Cada método setter tiene nombre descriptivo (self-documenting).
 * - Los parámetros obligatorios van en el constructor; los opcionales
 *   se configuran mediante métodos encadenados (fluent API).
 * - Se puede validar progresivamente: valores obligatorios al inicio,
 *   valores de dominio en cada setter, y consistencia global en build().
 *
 * El método reiniciar() permite reutilizar la misma instancia del builder
 * para construir múltiples cuentas, siguiendo el patrón GoF donde el Director
 * recibe un Builder y lo reutiliza.
 */
public class CuentaBancariaBuilder {

    private static final double LIMITE_DEFAULT = 100000.0;

    private String titular;
    private String dni;
    private TipoCuenta tipoCuenta;
    private Moneda moneda;
    private boolean tarjetaDebito;
    private boolean chequera;
    private boolean homeBanking;
    private double limiteExtraccion = LIMITE_DEFAULT;

    /**
     * Constructor sin validacion, usado internamente por Director y Main.
     * El builder se inicializa sin datos y se configura via reiniciar().
     */
    public CuentaBancariaBuilder() {
    }

    public CuentaBancariaBuilder(String titular, String dni, TipoCuenta tipoCuenta, Moneda moneda) {
        reiniciar(titular, dni, tipoCuenta, moneda);
    }

    /**
     * Reinicia el builder con nuevos valores obligatorios, permitiendo su reutilización.
     * Evita crear una nueva instancia del builder para cada cuenta (GoF clásico).
     */
    public CuentaBancariaBuilder reiniciar(String titular, String dni, TipoCuenta tipoCuenta, Moneda moneda) {
        if (titular == null || titular.trim().isEmpty()) {
            throw new IllegalArgumentException("El titular es obligatorio");
        }
        if (dni == null || dni.trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI es obligatorio");
        }
        if (!dni.matches("\\d+")) {
            throw new IllegalArgumentException("El DNI debe contener solo dígitos numéricos");
        }
        if (tipoCuenta == null) {
            throw new IllegalArgumentException("El tipo de cuenta es obligatorio");
        }
        if (moneda == null) {
            throw new IllegalArgumentException("La moneda es obligatoria");
        }
        this.titular = titular;
        this.dni = dni;
        this.tipoCuenta = tipoCuenta;
        this.moneda = moneda;
        this.tarjetaDebito = false;
        this.chequera = false;
        this.homeBanking = false;
        this.limiteExtraccion = LIMITE_DEFAULT;
        return this;
    }

    public CuentaBancariaBuilder conTarjetaDebito(boolean tarjetaDebito) {
        this.tarjetaDebito = tarjetaDebito;
        return this;
    }

    public CuentaBancariaBuilder conChequera(boolean chequera) {
        this.chequera = chequera;
        return this;
    }

    public CuentaBancariaBuilder conHomeBanking(boolean homeBanking) {
        this.homeBanking = homeBanking;
        return this;
    }

    public CuentaBancariaBuilder conLimiteExtraccion(double limiteExtraccion) {
        if (limiteExtraccion <= 0) {
            throw new IllegalArgumentException("El límite de extracción debe ser un valor positivo");
        }
        this.limiteExtraccion = limiteExtraccion;
        return this;
    }

    public CuentaBancaria build() {
        if (titular == null || titular.trim().isEmpty()) {
            throw new IllegalStateException("No se puede construir la cuenta: el titular es obligatorio");
        }
        if (dni == null || dni.trim().isEmpty()) {
            throw new IllegalStateException("No se puede construir la cuenta: el DNI es obligatorio");
        }
        if (tipoCuenta == null) {
            throw new IllegalStateException("No se puede construir la cuenta: el tipo de cuenta es obligatorio");
        }
        if (moneda == null) {
            throw new IllegalStateException("No se puede construir la cuenta: la moneda es obligatoria");
        }
        return new CuentaBancaria(this);
    }

    public String getTitular() { return titular; }
    public String getDni() { return dni; }
    public TipoCuenta getTipoCuenta() { return tipoCuenta; }
    public Moneda getMoneda() { return moneda; }
    public boolean tieneTarjetaDebito() { return tarjetaDebito; }
    public boolean tieneChequera() { return chequera; }
    public boolean tieneHomeBanking() { return homeBanking; }
    public double getLimiteExtraccion() { return limiteExtraccion; }
}
