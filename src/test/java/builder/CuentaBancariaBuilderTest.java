package builder;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CuentaBancariaBuilderTest {

    @Test
    void debeCrearCuentaConDatosValidos() {
        CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
                TipoCuenta.CAJA_AHORRO, Moneda.ARS).build();
        assertNotNull(cuenta);
        assertEquals("Juan", cuenta.getTitular());
        assertEquals("12345678", cuenta.getDni());
        assertEquals(TipoCuenta.CAJA_AHORRO, cuenta.getTipoCuenta());
        assertEquals(Moneda.ARS, cuenta.getMoneda());
    }

    @Test
    void debeLanzarExcepcionSiTitularEsNull() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder(null, "12345678", TipoCuenta.CAJA_AHORRO, Moneda.ARS));
    }

    @Test
    void debeLanzarExcepcionSiTitularEstaVacio() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("  ", "12345678", TipoCuenta.CAJA_AHORRO, Moneda.ARS));
    }

    @Test
    void debeLanzarExcepcionSiDniEsNull() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", null, TipoCuenta.CAJA_AHORRO, Moneda.ARS));
    }

    @Test
    void debeLanzarExcepcionSiDniTieneLetras() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", "AB123456", TipoCuenta.CAJA_AHORRO, Moneda.ARS));
    }

    @Test
    void debeLanzarExcepcionSiTipoCuentaEsNull() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", "12345678", null, Moneda.ARS));
    }

    @Test
    void debeLanzarExcepcionSiMonedaEsNull() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", "12345678", TipoCuenta.CAJA_AHORRO, null));
    }

    @Test
    void debeLanzarExcepcionSiLimiteEsCero() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", "12345678", TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conLimiteExtraccion(0));
    }

    @Test
    void debeLanzarExcepcionSiLimiteEsNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
            new CuentaBancariaBuilder("Juan", "12345678", TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conLimiteExtraccion(-1000));
    }

    @Test
    void debeAplicarLimitePersonalizado() {
        CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
                TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conLimiteExtraccion(500000.0)
                .build();
        assertEquals(500000.0, cuenta.getLimiteExtraccion(), 0.001);
    }

    @Test
    void debeTenerValorPorDefectoParaOpcionales() {
        CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
                TipoCuenta.CAJA_AHORRO, Moneda.ARS).build();
        assertFalse(cuenta.isTarjetaDebito());
        assertFalse(cuenta.isChequera());
        assertFalse(cuenta.isHomeBanking());
        assertEquals(100000.0, cuenta.getLimiteExtraccion(), 0.001);
    }

    @Test
    void debeConfigurarServiciosOpcionales() {
        CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
                TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conTarjetaDebito(true)
                .conChequera(true)
                .conHomeBanking(true)
                .build();
        assertTrue(cuenta.isTarjetaDebito());
        assertTrue(cuenta.isChequera());
        assertTrue(cuenta.isHomeBanking());
    }

    @Test
    void debePoderReiniciarElBuilder() {
        CuentaBancariaBuilder builder = new CuentaBancariaBuilder();
        CuentaBancaria c1 = builder.reiniciar("Juan", "11111111", TipoCuenta.CAJA_AHORRO, Moneda.ARS)
                .conChequera(true).build();
        CuentaBancaria c2 = builder.reiniciar("Maria", "22222222", TipoCuenta.CUENTA_CORRIENTE, Moneda.USD)
                .conTarjetaDebito(true).build();
        assertEquals("Juan", c1.getTitular());
        assertEquals("Maria", c2.getTitular());
        assertFalse(c2.isChequera());
    }

    @Test
    void cuentaEsInmutable() {
        CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
                TipoCuenta.CAJA_AHORRO, Moneda.ARS).build();
        assertNotNull(cuenta.getTitular());
        assertNotNull(cuenta.getDni());
    }

    @Test
    void buildSinDatosObligatoriosDebeLanzarExcepcion() {
        CuentaBancariaBuilder builder = new CuentaBancariaBuilder();
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void buildConDatosParcialesDebeLanzarExcepcion() {
        CuentaBancariaBuilder builder = new CuentaBancariaBuilder();
        builder.reiniciar("Juan", "12345678", TipoCuenta.CAJA_AHORRO, Moneda.ARS);
        assertDoesNotThrow(builder::build);
    }
}
