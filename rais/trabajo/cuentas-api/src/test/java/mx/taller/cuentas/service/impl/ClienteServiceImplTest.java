package mx.taller.cuentas.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas.exception.CorreoDuplicadoException;
import mx.taller.cuentas.exception.ClienteNoEncontradoException;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private static Cliente cliente(long id, String nombre, String correo) {
        Cliente cliente = new Cliente(nombre, correo, BigDecimal.ZERO);
        cliente.setId(id);
        return cliente;
    }

    @Test
    void registrarGuardaUnClienteConCorreoNuevo() {
        when(clienteRepository.findByCorreo("ana@example.com")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocacion -> {
            Cliente guardado = invocacion.getArgument(0);
            guardado.setId(1L);
            return guardado;
        });

        Cliente cliente = clienteService.registrar("Ana López", "ana@example.com", new BigDecimal("125.50"));

        assertEquals(1L, cliente.getId());
        assertEquals("Ana López", cliente.getNombre());
        assertEquals("ana@example.com", cliente.getCorreo());
        assertEquals(0, new BigDecimal("125.50").compareTo(cliente.getSaldo()));
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void registrarRechazaUnCorreoYaRegistrado() {
        Cliente existente = new Cliente("Ana López", "ana@example.com", BigDecimal.ZERO);
        when(clienteRepository.findByCorreo("ana@example.com")).thenReturn(Optional.of(existente));

        assertThrows(CorreoDuplicadoException.class,
            () -> clienteService.registrar("Ana López", "ana@example.com", BigDecimal.ZERO));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void consultarDevuelveElClienteEncontrado() {
        Cliente existente = cliente(1L, "Ana López", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertSame(existente, clienteService.consultar(1L));
    }

    @Test
    void consultarClienteInexistenteLanzaExcepcion() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoEncontradoException.class, () -> clienteService.consultar(99L));
    }

    @Test
    void listarDevuelveLosClientesDelRepositorio() {
        List<Cliente> clientes = List.of(
                cliente(1L, "Ana López", "ana@example.com"),
                cliente(2L, "Luis Pérez", "luis@example.com"));
        when(clienteRepository.findAll()).thenReturn(clientes);

        assertEquals(clientes, clienteService.listar());
    }

    @Test
    void buscarPorNombreIgnoraMayusculasYDevuelveCoincidencias() {
        List<Cliente> coincidencias = List.of(cliente(1L, "Ana López", "ana@example.com"));
        when(clienteRepository.findByNombreContainingIgnoreCase("ana")).thenReturn(coincidencias);

        assertEquals(coincidencias, clienteService.buscarPorNombre("ana"));
    }

    @Test
    void actualizarModificaNombreYCorreoDelClienteExistente() {
        Cliente existente = cliente(1L, "Ana López", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(clienteRepository.findByCorreo("ana.nueva@example.com")).thenReturn(Optional.empty());
        when(clienteRepository.save(existente)).thenReturn(existente);

        Cliente actualizado = clienteService.actualizar(
            1L, "Ana María López", "ana.nueva@example.com", new BigDecimal("200.00"));

        assertEquals("Ana María López", actualizado.getNombre());
        assertEquals("ana.nueva@example.com", actualizado.getCorreo());
        assertEquals(0, new BigDecimal("200.00").compareTo(actualizado.getSaldo()));
        verify(clienteRepository).save(existente);
    }

    @Test
    void actualizarRechazaCorreoDeOtroCliente() {
        Cliente existente = cliente(1L, "Ana López", "ana@example.com");
        Cliente otro = cliente(2L, "Luis Pérez", "luis@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(clienteRepository.findByCorreo("luis@example.com")).thenReturn(Optional.of(otro));

        assertThrows(CorreoDuplicadoException.class,
            () -> clienteService.actualizar(1L, "Ana López", "luis@example.com", BigDecimal.ZERO));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizarPermiteConservarElCorreoDelMismoCliente() {
        Cliente existente = cliente(1L, "Ana López", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(clienteRepository.findByCorreo("ana@example.com")).thenReturn(Optional.of(existente));
        when(clienteRepository.save(existente)).thenReturn(existente);

        Cliente actualizado = clienteService.actualizar(
            1L, "Ana María López", "ana@example.com", new BigDecimal("300.00"));

        assertEquals("Ana María López", actualizado.getNombre());
        assertEquals(0, new BigDecimal("300.00").compareTo(actualizado.getSaldo()));
        verify(clienteRepository).save(existente);
    }

    @Test
    void desactivarMarcaElClienteComoInactivoYLoGuarda() {
        Cliente existente = cliente(1L, "Ana López", "ana@example.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(clienteRepository.save(existente)).thenReturn(existente);

        clienteService.desactivar(1L);

        assertFalse(existente.isActivo());
        verify(clienteRepository).save(existente);
    }

    @Test
    void desactivarClienteInexistenteLanzaExcepcion() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoEncontradoException.class, () -> clienteService.desactivar(99L));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    
}