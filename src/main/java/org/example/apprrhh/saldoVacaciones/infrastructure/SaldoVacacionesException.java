package org.example.apprrhh.saldoVacaciones.infrastructure;

public class SaldoVacacionesException extends RuntimeException {
    public SaldoVacacionesException(String message) {
        super(message);
    }
    
    public SaldoVacacionesException(String message, Throwable cause) {
        super(message, cause);
    }
}
