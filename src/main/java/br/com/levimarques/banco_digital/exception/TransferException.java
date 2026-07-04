package br.com.levimarques.banco_digital.exception;

public class TransferException extends RuntimeException {

    public TransferException(String message) {
        super(message);
    }
}
