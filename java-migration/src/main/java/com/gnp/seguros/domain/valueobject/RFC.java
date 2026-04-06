package com.gnp.seguros.domain.valueobject;

import java.util.regex.Pattern;

/**
 * Value Object: RFC (Registro Federal de Contribuyentes)
 * Representa el RFC mexicano
 * 
 * Migrado desde: POL-ASEG-RFC PIC X(13) (COBOL)
 */
public record RFC(String valor) {
    
    private static final Pattern RFC_PATTERN = Pattern.compile("^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$");
    
    public RFC {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("RFC no puede ser nulo o vacío");
        }
        
        String rfcLimpio = valor.trim().toUpperCase();
        
        if (rfcLimpio.length() != 13 && rfcLimpio.length() != 12) {
            throw new IllegalArgumentException(
                    "RFC debe tener 12 o 13 caracteres. Recibido: " + rfcLimpio.length());
        }
        
        if (!RFC_PATTERN.matcher(rfcLimpio).matches()) {
            throw new IllegalArgumentException(
                    "Formato de RFC inválido: " + rfcLimpio);
        }
        
        valor = rfcLimpio;
    }
    
    public static RFC of(String valor) {
        return new RFC(valor);
    }
    
    /**
     * Verifica si el RFC es de persona física
     */
    public boolean esPersonaFisica() {
        return valor.length() == 13;
    }
    
    /**
     * Verifica si el RFC es de persona moral
     */
    public boolean esPersonaMoral() {
        return valor.length() == 12;
    }
    
    @Override
    public String toString() {
        return valor;
    }
}

// Made with Bob
