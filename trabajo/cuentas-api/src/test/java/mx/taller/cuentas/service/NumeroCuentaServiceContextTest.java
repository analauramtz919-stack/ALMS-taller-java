package mx.taller.cuentas.service;

import mx.taller.cuentas.service.implementacion.NumeroCuentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class NumeroCuentaServiceContextTest {

    private final NumeroCuentaService numeroCuentaService;

    @Autowired
    public NumeroCuentaServiceContextTest(
            NumeroCuentaService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }

    @Test
    void beanExisteYEsDeTipoCorrecto() {
        assertNotNull(numeroCuentaService);

        assertInstanceOf(
                NumeroCuentaServiceImpl.class,
                numeroCuentaService
        );
    }

    @Test
    void beanDevuelveNumeroDeDiezDigitos() {
        String numero = numeroCuentaService.siguiente();

        assertTrue(numero.matches("\\d{10}"));
    }
}