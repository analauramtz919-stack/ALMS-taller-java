package mx.taller.cuentas.models;


import java.math.BigDecimal;


import lombok.Getter;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.SaldoInsuficienteException;


public class Cuenta {
    
    @Getter
    private Long id;
    private String numero;
    @Getter
    private String titular;
    private BigDecimal saldo;


    public Cuenta(String numero, String titular, BigDecimal saldoInicial) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
        this.id = null;
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial;
    }


    public void cargar(BigDecimal monto) {
        if (monto.compareTo(saldo) > 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }
        saldo = saldo.subtract(monto);
    }


    public String getNumero() {
        return numero;
    }


    public BigDecimal getSaldo() {
        return saldo;
    }


}