package com.gnp.seguros.domain.valueobject;

import java.util.Arrays;

/**
 * Value Object: Estado de Póliza
 * Representa los posibles estados de una póliza
 * 
 * Migrado desde: POL-ESTADO PIC X(01) (COBOL)
 * Valores: A=Activa, V=Vencida, C=Cancelada
 */
public enum EstadoPoliza {
    
    ACTIVA('A', "Activa"),
    VENCIDA('V', "Vencida"),
    CANCELADA('C', "Cancelada");
    
    private final char codigo;
    private final String descripcion;
    
    EstadoPoliza(char codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }
    
    public char getCodigo() {
        return codigo;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    /**
     * Obtiene el estado por su código
     * @param codigo Código del estado (A, V, C)
     * @return EstadoPoliza correspondiente
     * @throws IllegalArgumentException si el código no es válido
     */
    public static EstadoPoliza fromCodigo(char codigo) {
        return Arrays.stream(values())
                .filter(estado -> estado.codigo == codigo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Estado de póliza inválido: " + codigo + ". Valores válidos: A, V, C"));
    }
    
    public static EstadoPoliza fromCodigo(String codigo) {
        if (codigo == null || codigo.length() != 1) {
            throw new IllegalArgumentException("Código de estado debe ser un solo carácter");
        }
        return fromCodigo(codigo.charAt(0));
    }
    
    /**
     * Verifica si un código es válido
     */
    public static boolean esCodigoValido(char codigo) {
        return Arrays.stream(values())
                .anyMatch(estado -> estado.codigo == codigo);
    }
    
    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}

// Made with Bob
