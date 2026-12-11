package mx.taller.cuentas.service;

import java.math.BigDecimal;
import java.util.List;

import mx.taller.cuentas.model.Cliente;

public interface ClienteService {

	Cliente registrar(String nombre, String correo, BigDecimal saldo);

	Cliente consultar(Long id);

	List<Cliente> listar();

	List<Cliente> buscarPorNombre(String texto);

	Cliente actualizar(Long id, String nombre, String correo, BigDecimal saldo);

	void desactivar(Long id);
}
