package com.gnp.seguros.domain.valueobject;

import java.util.Arrays;

/**
 * Value Object: Tipo de Póliza
 * Representa los diferentes tipos de pólizas disponibles
 * 
 * Migrado desde: POL-TIPO PIC X(02) (COBOL)
 * Valores válidos: 01-05
 */
public enum TipoPoliza {
    
    VIDA("01", "Vida", 1.0000),
    GASTOS_MEDICOS("02", "Gastos Médicos Mayores", 1.2500),
    AUTO("03", "Automóvil", 1.5000),
    DAÑOS("04", "Daños", 2.0000),
    AHORRO("05", "Ahorro", 2.5000);
    
    private final String codigo;
    private final String descripcion;
    private final double factorBase;
    
    TipoPoliza(String codigo, String descripcion, double factorBase) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.factorBase = factorBase;
    }
    
    public String getCodigo() {
        return codigo;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public double getFactorBase() {
        return factorBase;
    }
    
    /**
     * Obtiene el tipo de póliza por su código
     * @param codigo Código del tipo (01-05)
     * @return TipoPoliza correspondiente
     * @throws IllegalArgumentException si el código no es válido
     */
    public static TipoPoliza fromCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(tipo -> tipo.codigo.equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tipo de póliza inválido: " + codigo + ". Valores válidos: 01-05"));
    }
    
    /**
     * Verifica si un código es válido
     */
    public static boolean esCodigoValido(String codigo) {
        return Arrays.stream(values())
                .anyMatch(tipo -> tipo.codigo.equals(codigo));
    }
    
    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}

// Made with Bob
