package mx.taller.cuentas.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.Resource.CuentaResource;
import mx.taller.cuentas.exception.CuentaNoEncontradaException;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.service.CuentaService;

/**
 * Material base del módulo 10: la prueba unitaria del recurso.
 * CuentaResource se prueba como una clase Java más: el servicio es un mock,
 * no hay servidor ni HTTP. Las pruebas las escribes tú (demo y práctica guiada).
 */
@ExtendWith(MockitoExtension.class)
class CuentaResourceTest {

    @Mock
    private CuentaService cuentaService;

    @InjectMocks
    private CuentaResource cuentaResource;

    @Test
@DisplayName("consultar responde 200 con la cuenta que devuelve el servicio")
void consultarResponde200ConLaCuenta() {
    Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
    cuenta.setId(1L);
    when(cuentaService.consultar(1L)).thenReturn(cuenta);

    Response response = cuentaResource.consultar(1L);

    assertEquals(200, response.getStatus());
    assertSame(cuenta, response.getEntity());
}

@Test
@DisplayName("consultar una cuenta inexistente deja pasar la excepción")
void consultarInexistenteLanzaLaExcepcion() {
    when(cuentaService.consultar(99L)).thenThrow(new CuentaNoEncontradaException(99L));

    assertThrows(CuentaNoEncontradaException.class, () -> cuentaResource.consultar(99L));
}

}
