package com.gnp.seguros.domain.exception;

/**
 * Excepción de dominio para errores de validación
 * Migrado desde: ERRORES.cpy (COBOL)
 */
public class ValidationException extends RuntimeException {
    
    private final String errorCode;
    
    public ValidationException(String message) {
        super(message);
        this.errorCode = "E999";
    }
    
    public ValidationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public ValidationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    @Override
    public String toString() {
        return "ValidationException{" +
                "errorCode='" + errorCode + '\'' +
                ", message='" + getMessage() + '\'' +
                '}';
    }
}

// Made with Bob
