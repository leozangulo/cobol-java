package com.gnp.seguros.domain.valueobject;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Value Object: Datos de Póliza
 * Representa la información financiera y temporal de la póliza
 * 
 * Migrado desde: POL-DATOS (COBOL)
 */
@Getter
@Builder(toBuilder = true)
public class DatosPoliza {
    
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final BigDecimal prima;
    private final BigDecimal sumaAsegurada;
    private final EstadoPoliza estado;
    private final Long numeroAgente;
    
    private DatosPoliza(LocalDate fechaInicio, LocalDate fechaFin, 
                        BigDecimal prima, BigDecimal sumaAsegurada,
                        EstadoPoliza estado, Long numeroAgente) {
        this.fechaInicio = Objects.requireNonNull(fechaInicio, "Fecha de inicio no puede ser nula");
        this.fechaFin = Objects.requireNonNull(fechaFin, "Fecha de fin no puede ser nula");
        this.prima = Objects.requireNonNull(prima, "Prima no puede ser nula");
        this.sumaAsegurada = Objects.requireNonNull(sumaAsegurada, "Suma asegurada no puede ser nula");
        this.estado = Objects.requireNonNull(estado, "Estado no puede ser nulo");
        this.numeroAgente = numeroAgente;
        
        validarFechas(fechaInicio, fechaFin);
        validarMontos(prima, sumaAsegurada);
        validarAgente(numeroAgente);
    }
    
    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (fin.isBefore(inicio) || fin.isEqual(inicio)) {
            throw new IllegalArgumentException(
                    "Fecha de fin debe ser posterior a fecha de inicio. Inicio: " + 
                    inicio + ", Fin: " + fin);
        }
    }
    
    private void validarMontos(BigDecimal prima, BigDecimal suma) {
        if (prima.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Prima no puede ser negativa: " + prima);
        }
        
        if (suma.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Suma asegurada debe ser mayor a cero: " + suma);
        }
        
        if (suma.compareTo(new BigDecimal("99999999999.99")) > 0) {
            throw new IllegalArgumentException("Suma asegurada excede el máximo permitido: " + suma);
        }
    }
    
    private void validarAgente(Long numeroAgente) {
        if (numeroAgente != null && (numeroAgente <= 0 || numeroAgente > 999999)) {
            throw new IllegalArgumentException("Número de agente inválido: " + numeroAgente);
        }
    }
    
    /**
     * Actualiza la prima
     * @param nuevaPrima Nueva prima
     * @return Nueva instancia con la prima actualizada
     */
    public DatosPoliza actualizarPrima(BigDecimal nuevaPrima) {
        return this.toBuilder()
                .prima(nuevaPrima)
                .build();
    }
    
    /**
     * Cambia el estado
     * @param nuevoEstado Nuevo estado
     * @return Nueva instancia con el estado actualizado
     */
    public DatosPoliza cambiarEstado(EstadoPoliza nuevoEstado) {
        return this.toBuilder()
                .estado(nuevoEstado)
                .build();
    }
    
    /**
     * Verifica si la póliza está vigente en una fecha
     */
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
    }
    
    /**
     * Calcula los días de vigencia
     */
    public long getDiasVigencia() {
        return java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaFin);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DatosPoliza that = (DatosPoliza) o;
        return Objects.equals(fechaInicio, that.fechaInicio) &&
                Objects.equals(fechaFin, that.fechaFin) &&
                Objects.equals(prima, that.prima) &&
                Objects.equals(sumaAsegurada, that.sumaAsegurada) &&
                estado == that.estado;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(fechaInicio, fechaFin, prima, sumaAsegurada, estado);
    }
    
    @Override
    public String toString() {
        return "DatosPoliza{" +
                "fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", prima=" + prima +
                ", sumaAsegurada=" + sumaAsegurada +
                ", estado=" + estado +
                ", numeroAgente=" + numeroAgente +
                '}';
    }
}

// Made with Bob
