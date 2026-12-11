package mx.taller.cuentas.exception;

public class CorreoDuplicadoException extends ReglaNegocioException {
    
	public CorreoDuplicadoException(String mensaje) {
		super(mensaje);
	}
}
