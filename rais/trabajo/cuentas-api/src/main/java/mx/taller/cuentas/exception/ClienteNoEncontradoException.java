package mx.taller.cuentas.exception;

public class ClienteNoEncontradoException extends RecursoNoEncontradoException {
    
	public ClienteNoEncontradoException(Long id) {
		super("No se encontró el cliente " + id);
	}
}
