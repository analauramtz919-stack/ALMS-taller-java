package mx.taller.cuentas.Resource;

import java.net.URI;
import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.springframework.stereotype.Component;

import mx.taller.cuentas.Dto.ClienteRequestDto;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.service.ClienteService;

@Component
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

	private final ClienteService clienteService;

	public ClienteResource(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@GET
	public List<Cliente> listar() {
		return clienteService.listar();
	}

	@GET
	@Path("/{id}")
	public Response consultar(@PathParam("id") Long id) {
		return Response.ok(clienteService.consultar(id)).build();
	}

	@POST
	public Response crear(ClienteRequestDto dto) {
		Cliente cliente = clienteService.registrar(dto.getNombre(), dto.getCorreo(), dto.getSaldo());
		return Response.created(URI.create("/clientes/" + cliente.getId()))
				.entity(cliente)
				.build();
	}

	@PUT
	@Path("/{id}")
	public Response actualizar(@PathParam("id") Long id, ClienteRequestDto dto) {
		Cliente cliente = clienteService.actualizar(id, dto.getNombre(), dto.getCorreo(), dto.getSaldo());
		return Response.ok(cliente).build();
	}

	@DELETE
	@Path("/{id}")
	public Response eliminar(@PathParam("id") Long id) {
		clienteService.desactivar(id);
		return Response.noContent().build();
	}
}
