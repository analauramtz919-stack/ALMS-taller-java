package mx.taller.cuentas.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.taller.cuentas.Dto.ErrorDto;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.ReglaNegocioException;

@Provider
public class ReglaNegocioExceptionMapper implements ExceptionMapper<ReglaNegocioException> {

    @Override
    public Response toResponse(ReglaNegocioException ex) {
        Response.Status status = ex instanceof DatoInvalidoException
                ? Response.Status.BAD_REQUEST
                : Response.Status.CONFLICT;

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(ErrorDto.codigoDe(ex), ex.getMessage()))
                .build();
    }
}