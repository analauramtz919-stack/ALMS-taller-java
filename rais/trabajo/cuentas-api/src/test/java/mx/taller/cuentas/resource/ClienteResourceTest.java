package mx.taller.cuentas.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.Dto.ClienteRequestDto;
import mx.taller.cuentas.Resource.ClienteResource;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.service.ClienteService;

@ExtendWith(MockitoExtension.class)
class ClienteResourceTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteResource clienteResource;

    private ClienteRequestDto dto(String nombre, String correo, String saldo) {
        ClienteRequestDto dto = new ClienteRequestDto();
        dto.setNombre(nombre);
        dto.setCorreo(correo);
        dto.setSaldo(new BigDecimal(saldo));
        return dto;
    }

    @Test
    void listarDevuelveClientes() {
        List<Cliente> clientes = List.of(new Cliente("Ana López", "ana@example.com", new BigDecimal("25.00")));
        when(clienteService.listar()).thenReturn(clientes);

        assertSame(clientes, clienteResource.listar());
    }

    @Test
    void consultarResponde200ConElCliente() {
        Cliente cliente = new Cliente("Ana López", "ana@example.com", new BigDecimal("25.00"));
        cliente.setId(1L);
        when(clienteService.consultar(1L)).thenReturn(cliente);

        Response response = clienteResource.consultar(1L);

        assertEquals(200, response.getStatus());
        assertSame(cliente, response.getEntity());
    }

    @Test
    void crearResponde201ConLocationYCliente() {
        ClienteRequestDto dto = dto("Ana López", "ana@example.com", "25.00");
        Cliente cliente = new Cliente("Ana López", "ana@example.com", new BigDecimal("25.00"));
        cliente.setId(1L);
        when(clienteService.registrar("Ana López", "ana@example.com", new BigDecimal("25.00")))
                .thenReturn(cliente);

        Response response = clienteResource.crear(dto);

        assertEquals(201, response.getStatus());
        assertEquals("/clientes/1", response.getLocation().toString());
        assertSame(cliente, response.getEntity());
        verify(clienteService).registrar("Ana López", "ana@example.com", new BigDecimal("25.00"));
    }

    @Test
    void actualizarResponde200ConElClienteActualizado() {
        ClienteRequestDto dto = dto("Ana María López", "ana@example.com", "50.00");
        Cliente cliente = new Cliente("Ana María López", "ana@example.com", new BigDecimal("50.00"));
        when(clienteService.actualizar(1L, "Ana María López", "ana@example.com", new BigDecimal("50.00")))
                .thenReturn(cliente);

        Response response = clienteResource.actualizar(1L, dto);

        assertEquals(200, response.getStatus());
        assertSame(cliente, response.getEntity());
    }

    @Test
    void eliminarResponde204() {
        Response response = clienteResource.eliminar(1L);

        assertEquals(204, response.getStatus());
        verify(clienteService).desactivar(1L);
    }
}