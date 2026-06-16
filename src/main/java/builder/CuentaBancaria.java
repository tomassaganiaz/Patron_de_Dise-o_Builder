package builder;

/**
 * Clase producto del patrón Builder. Representa una cuenta bancaria con
 * todos sus datos obligatorios y opcionales.
 *
 * El constructor es paquete-privado, forzando la creación exclusivamente
 * a través de CuentaBancariaBuilder (RF-06). Esto garantiza que solo
 * se puedan construir cuentas válidas y completas.
 *
 * Una vez construida, la cuenta es inmutable (todos sus atributos son final).
 * Esto asegura que los datos no puedan modificarse después de la creación.
 */
public class CuentaBancaria {

    // --- Atributos obligatorios (RF-02) ---
    private final String titular;
    private final String dni;
    private final TipoCuenta tipoCuenta;
    private final Moneda moneda;

    // --- Atributos opcionales (RF-03) ---
    private final boolean tarjetaDebito;
    private final boolean chequera;
    private final boolean homeBanking;
    private final double limiteExtraccion;

    /**
     * Constructor paquete-privado. Solo CuentaBancariaBuilder puede invocarlo.
     * Extrae los valores validados del builder para construir el objeto inmutable.
     */
    CuentaBancaria(CuentaBancariaBuilder builder) {
        this.titular = builder.getTitular();
        this.dni = builder.getDni();
        this.tipoCuenta = builder.getTipoCuenta();
        this.moneda = builder.getMoneda();
        this.tarjetaDebito = builder.tieneTarjetaDebito();
        this.chequera = builder.tieneChequera();
        this.homeBanking = builder.tieneHomeBanking();
        this.limiteExtraccion = builder.getLimiteExtraccion();
    }

    /**
     * Muestra todos los datos de la cuenta por consola (RF-07).
     * Delega en toString() para mantener la lógica de formateo en un solo lugar.
     */
    public void mostrarDatos() {
        System.out.print(this.toString());
    }

    /**
     * Retorna una representación formateada de todos los datos de la cuenta.
     * Usa System.lineSeparator() para garantizar portabilidad entre SO.
     */
    @Override
    public String toString() {
        String sep = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("=====================================").append(sep);
        sb.append("        DATOS DE LA CUENTA           ").append(sep);
        sb.append("=====================================").append(sep);
        sb.append("Titular: ").append(titular != null ? titular : "N/D").append(sep);
        sb.append("DNI: ").append(dni != null ? dni : "N/D").append(sep);
        sb.append("Tipo de Cuenta: ").append(tipoCuenta != null ? tipoCuenta.getDescripcion() : "N/D").append(sep);
        sb.append("Moneda: ").append(moneda != null ? moneda.getDescripcion() + " (" + moneda.name() + ")" : "N/D").append(sep);
        sb.append("Tarjeta de Débito: ").append(tarjetaDebito ? "Sí" : "No").append(sep);
        sb.append("Chequera: ").append(chequera ? "Sí" : "No").append(sep);
        sb.append("Home Banking: ").append(homeBanking ? "Sí" : "No").append(sep);
        sb.append("Límite de Extracción: ").append(String.format("$%,.2f", limiteExtraccion)).append(sep);
        sb.append("=====================================").append(sep);
        return sb.toString();
    }

    // --- Getters públicos (solo lectura, la cuenta es inmutable) ---
    public String getTitular() { return titular; }
    public String getDni() { return dni; }
    public TipoCuenta getTipoCuenta() { return tipoCuenta; }
    public Moneda getMoneda() { return moneda; }
    public boolean isTarjetaDebito() { return tarjetaDebito; }
    public boolean isChequera() { return chequera; }
    public boolean isHomeBanking() { return homeBanking; }
    public double getLimiteExtraccion() { return limiteExtraccion; }
}
