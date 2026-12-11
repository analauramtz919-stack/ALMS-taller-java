package mx.taller.cuentas.exception.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.Dto.ErrorDto;
import mx.taller.cuentas.exception.CorreoDuplicadoException;
import mx.taller.cuentas.exception.DatoInvalidoException;

class ReglaNegocioExceptionMapperTest {

    private final ReglaNegocioExceptionMapper mapper = new ReglaNegocioExceptionMapper();

    @Test
    void correoDuplicadoSeConvierteEn409() {
        Response response = mapper.toResponse(new CorreoDuplicadoException("Correo ocupado"));

        assertEquals(409, response.getStatus());
        assertEquals("CORREO_DUPLICADO", ((ErrorDto) response.getEntity()).getCodigo());
    }

    @Test
    void datoInvalidoSeConvierteEn400() {
        Response response = mapper.toResponse(new DatoInvalidoException("Dato inválido"));

        assertEquals(400, response.getStatus());
        assertEquals("DATO_INVALIDO", ((ErrorDto) response.getEntity()).getCodigo());
    }
}