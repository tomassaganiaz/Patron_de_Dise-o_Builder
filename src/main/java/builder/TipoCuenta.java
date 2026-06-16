package builder;

/**
 * Enumeración que define los tipos de cuenta bancaria soportados por el sistema.
 * Cada constante incluye una descripción legible para mostrar al usuario.
 *
 * Cumple con el Principio de Abierto/Cerrado (OCP): 
 * agregar un nuevo tipo solo implica añadir una constante.
 */
public enum TipoCuenta {
    CAJA_AHORRO("Caja de Ahorro"),
    CUENTA_CORRIENTE("Cuenta Corriente");

    private final String descripcion;

    TipoCuenta(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
