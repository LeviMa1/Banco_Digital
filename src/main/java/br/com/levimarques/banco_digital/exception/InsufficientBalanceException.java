package br.com.levimarques.banco_digital.exception;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(Long accountId) {
        super("Saldo insuficiente na conta: " + accountId);
    }
}
