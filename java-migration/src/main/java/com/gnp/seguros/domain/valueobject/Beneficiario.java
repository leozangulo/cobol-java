package com.gnp.seguros.domain.valueobject;

import lombok.Builder;
import lombok.Getter;

import java.util.Objects;

/**
 * Value Object: Beneficiario
 * Representa al beneficiario de una póliza
 * 
 * Migrado desde: POL-BENEF (COBOL)
 */
@Getter
@Builder(toBuilder = true)
public class Beneficiario {
    
    private final String nombre;
    private final RFC rfc;
    private final Integer porcentaje;
    
    private Beneficiario(String nombre, RFC rfc, Integer porcentaje) {
        this.nombre = Objects.requireNonNull(nombre, "Nombre del beneficiario no puede ser nulo");
        this.rfc = Objects.requireNonNull(rfc, "RFC del beneficiario no puede ser nulo");
        this.porcentaje = Objects.requireNonNull(porcentaje, "Porcentaje no puede ser nulo");
        
        validarNombre(nombre);
        validarPorcentaje(porcentaje);
    }
    
    private void validarNombre(String nombre) {
        if (nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del beneficiario no puede estar vacío");
        }
        if (nombre.length() > 40) {
            throw new IllegalArgumentException("Nombre del beneficiario no puede exceder 40 caracteres");
        }
    }
    
    private void validarPorcentaje(Integer porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException(
                    "Porcentaje debe estar entre 0 y 100. Recibido: " + porcentaje);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Beneficiario that = (Beneficiario) o;
        return Objects.equals(rfc, that.rfc);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(rfc);
    }
    
    @Override
    public String toString() {
        return "Beneficiario{" +
                "nombre='" + nombre + '\'' +
                ", rfc=" + rfc +
                ", porcentaje=" + porcentaje +
                '}';
    }
}

// Made with Bob
