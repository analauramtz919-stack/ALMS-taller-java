package mx.taller.cuentas.Dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequestDto {

	private String nombre;
	private String correo;
	private BigDecimal saldo;
}
