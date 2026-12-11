package mx.taller.cuentas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import mx.taller.cuentas.model.Cliente;

@DataJpaTest
class ClienteRepositoryTest {

	private final ClienteRepository clienteRepository;
	private final TestEntityManager entityManager;

	@Autowired
	ClienteRepositoryTest(ClienteRepository clienteRepository, TestEntityManager entityManager) {
		this.clienteRepository = clienteRepository;
		this.entityManager = entityManager;
	}

	private Cliente cliente(String nombre, String correo) {
		return new Cliente(nombre, correo, BigDecimal.ZERO);
	}

	private void sincronizarConLaBase() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void guardarAsignaId() {
		Cliente guardado = clienteRepository.save(cliente("Ana López", "ana@example.com"));

		assertNotNull(guardado.getId());
	}

	@Test
	void buscarPorCorreoDevuelveCoincidenciaOVacio() {
		clienteRepository.save(cliente("Ana López", "ana@example.com"));
		sincronizarConLaBase();

		assertTrue(clienteRepository.findByCorreo("ana@example.com").isPresent());
		assertTrue(clienteRepository.findByCorreo("no-existe@example.com").isEmpty());
	}

	@Test
	void guardarYConsultarConservaElSaldo() {
		Cliente guardado = clienteRepository.save(
				new Cliente("Ana López", "ana@example.com", new BigDecimal("1250.75")));
		sincronizarConLaBase();

		Cliente encontrado = clienteRepository.findById(guardado.getId()).orElseThrow();

		assertEquals(0, new BigDecimal("1250.75").compareTo(encontrado.getSaldo()));
	}

	@Test
	void buscarPorParteDelNombreIgnoraMayusculas() {
		clienteRepository.save(cliente("Ana López", "ana@example.com"));
		clienteRepository.save(cliente("Luis Pérez", "luis@example.com"));
		clienteRepository.save(cliente("Joana Díaz", "joana@example.com"));
		sincronizarConLaBase();

		List<Cliente> encontrados = clienteRepository.findByNombreContainingIgnoreCase("ANA");
		Set<String> correos = encontrados.stream().map(Cliente::getCorreo).collect(Collectors.toSet());

		assertEquals(Set.of("ana@example.com", "joana@example.com"), correos);
	}

	@Test
	void correoDuplicadoEsRechazadoPorLaBase() {
		clienteRepository.save(cliente("Ana López", "ana@example.com"));

		assertThrows(DataIntegrityViolationException.class,
				() -> clienteRepository.saveAndFlush(cliente("Ana María López", "ana@example.com")));
	}
}
