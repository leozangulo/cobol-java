package com.gnp.seguros.domain.valueobject;

import java.util.Arrays;

/**
 * Value Object: Sexo
 * Representa el sexo del asegurado
 * 
 * Migrado desde: POL-ASEG-SEX PIC X(01) (COBOL)
 * Valores: M=Masculino, F=Femenino
 */
public enum Sexo {
    
    MASCULINO('M', "Masculino", 1.1000),
    FEMENINO('F', "Femenino", 1.0000);
    
    private final char codigo;
    private final String descripcion;
    private final double factorPrima;
    
    Sexo(char codigo, String descripcion, double factorPrima) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.factorPrima = factorPrima;
    }
    
    public char getCodigo() {
        return codigo;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public double getFactorPrima() {
        return factorPrima;
    }
    
    /**
     * Obtiene el sexo por su código
     * @param codigo Código del sexo (M, F)
     * @return Sexo correspondiente
     * @throws IllegalArgumentException si el código no es válido
     */
    public static Sexo fromCodigo(char codigo) {
        return Arrays.stream(values())
                .filter(sexo -> sexo.codigo == codigo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sexo inválido: " + codigo + ". Valores válidos: M, F"));
    }
    
    public static Sexo fromCodigo(String codigo) {
        if (codigo == null || codigo.length() != 1) {
            throw new IllegalArgumentException("Código de sexo debe ser un solo carácter");
        }
        return fromCodigo(codigo.charAt(0));
    }
    
    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}

// Made with Bob
