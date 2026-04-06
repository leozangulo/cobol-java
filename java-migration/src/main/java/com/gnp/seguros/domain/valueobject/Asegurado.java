package com.gnp.seguros.domain.valueobject;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Value Object: Asegurado
 * Representa la información del asegurado
 * 
 * Migrado desde: POL-ASEG (COBOL)
 */
@Getter
@Builder(toBuilder = true)
public class Asegurado {
    
    private final String nombre;
    private final String apellido;
    private final RFC rfc;
    private final LocalDate fechaNacimiento;
    private final Sexo sexo;
    
    private Asegurado(String nombre, String apellido, RFC rfc, 
                      LocalDate fechaNacimiento, Sexo sexo) {
        this.nombre = Objects.requireNonNull(nombre, "Nombre no puede ser nulo");
        this.apellido = Objects.requireNonNull(apellido, "Apellido no puede ser nulo");
        this.rfc = Objects.requireNonNull(rfc, "RFC no puede ser nulo");
        this.fechaNacimiento = Objects.requireNonNull(fechaNacimiento, "Fecha de nacimiento no puede ser nula");
        this.sexo = Objects.requireNonNull(sexo, "Sexo no puede ser nulo");
        
        validarNombre(nombre);
        validarApellido(apellido);
        validarFechaNacimiento(fechaNacimiento);
    }
    
    private void validarNombre(String nombre) {
        if (nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre no puede estar vacío");
        }
        if (nombre.length() > 40) {
            throw new IllegalArgumentException("Nombre no puede exceder 40 caracteres");
        }
    }
    
    private void validarApellido(String apellido) {
        if (apellido.trim().isEmpty()) {
            throw new IllegalArgumentException("Apellido no puede estar vacío");
        }
        if (apellido.length() > 40) {
            throw new IllegalArgumentException("Apellido no puede exceder 40 caracteres");
        }
    }
    
    private void validarFechaNacimiento(LocalDate fecha) {
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha de nacimiento no puede ser futura");
        }
        if (fecha.isBefore(LocalDate.of(1900, 1, 1))) {
            throw new IllegalArgumentException("Fecha de nacimiento no puede ser anterior a 1900");
        }
    }
    
    /**
     * Calcula la edad del asegurado
     * @return Edad en años
     */
    public int calcularEdad() {
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
    
    /**
     * Calcula la edad del asegurado en una fecha específica
     * @param fecha Fecha de referencia
     * @return Edad en años
     */
    public int calcularEdadEn(LocalDate fecha) {
        return Period.between(fechaNacimiento, fecha).getYears();
    }
    
    /**
     * Obtiene el nombre completo
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Asegurado asegurado = (Asegurado) o;
        return Objects.equals(rfc, asegurado.rfc);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(rfc);
    }
    
    @Override
    public String toString() {
        return "Asegurado{" +
                "nombre='" + nombre + '\'' +
                ", apellido='" + apellido + '\'' +
                ", rfc=" + rfc +
                ", edad=" + calcularEdad() +
                ", sexo=" + sexo +
                '}';
    }
}

// Made with Bob
