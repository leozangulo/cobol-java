package com.gnp.seguros.domain.valueobject;

import java.util.Objects;

/**
 * Value Object: Número de Póliza
 * Representa el identificador único de una póliza
 * 
 * Migrado desde: POL-NUM PIC 9(10) (COBOL)
 */
public record NumeroPoliza(Long valor) {
    
    public NumeroPoliza {
        if (valor == null) {
            throw new IllegalArgumentException("El número de póliza no puede ser nulo");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("El número de póliza debe ser mayor a cero");
        }
        if (valor > 9999999999L) {
            throw new IllegalArgumentException("El número de póliza no puede exceder 10 dígitos");
        }
    }
    
    public static NumeroPoliza of(Long valor) {
        return new NumeroPoliza(valor);
    }
    
    public static NumeroPoliza of(String valor) {
        try {
            return new NumeroPoliza(Long.parseLong(valor));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Formato de número de póliza inválido: " + valor, e);
        }
    }
    
    @Override
    public String toString() {
        return String.format("%010d", valor);
    }
}

// Made with Bob
