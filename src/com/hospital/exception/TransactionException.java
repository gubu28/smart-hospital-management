package com.hospital.exception;

public class TransactionException extends ApplicationException {
    public TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
