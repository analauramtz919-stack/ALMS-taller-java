package mx.taller.cuentas.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import mx.taller.cuentas.exception.ClienteNoEncontradoException;
import mx.taller.cuentas.exception.CorreoDuplicadoException;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.repository.ClienteRepository;
import mx.taller.cuentas.service.ClienteService;

@Service
public class ClienteServiceImpl implements ClienteService {

	private final ClienteRepository clienteRepository;

	public ClienteServiceImpl(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Override
    public Cliente registrar(String nombre, String correo, BigDecimal saldo) {
        validarCorreoDisponible(correo, null);

        Cliente cliente = new Cliente(nombre, correo, saldo);
		return clienteRepository.save(cliente);
	}

    @Override
    public Cliente consultar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException(id));
    }

    @Override
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @Override
    public List<Cliente> buscarPorNombre(String texto) {
        return clienteRepository.findByNombreContainingIgnoreCase(texto);
    }

    @Override
    public Cliente actualizar(Long id, String nombre, String correo, BigDecimal saldo) {
        Cliente cliente = consultar(id);
        validarCorreoDisponible(correo, cliente.getId());
        cliente.setNombre(nombre);
        cliente.setCorreo(correo);
        cliente.setSaldo(saldo);
        return clienteRepository.save(cliente);
    }

    @Override
    public void desactivar(Long id) {
        Cliente cliente = consultar(id);
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    private void validarCorreoDisponible(String correo, Long clienteId) {
        clienteRepository.findByCorreo(correo).ifPresent(encontrado -> {
            if (clienteId == null || encontrado.getId() != clienteId) {
                throw new CorreoDuplicadoException("Ya existe un cliente con el correo: " + correo);
            }
        });
    }
}
