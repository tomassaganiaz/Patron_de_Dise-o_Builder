package builder;

/**
 * Enumeración que define las monedas disponibles para las cuentas bancarias.
 * Cada constante incluye una descripción legible para mostrar al usuario.
 *
 * Cumple con el Principio de Abierto/Cerrado (OCP):
 * agregar una nueva moneda solo implica añadir una constante.
 */
public enum Moneda {
    ARS("Pesos Argentinos"),
    USD("Dólares Estadounidenses");

    private final String descripcion;

    Moneda(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
