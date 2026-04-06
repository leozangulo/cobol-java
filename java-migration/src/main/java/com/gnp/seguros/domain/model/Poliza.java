package com.gnp.seguros.domain.model;

import com.gnp.seguros.domain.valueobject.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad de dominio: Póliza de Seguro
 * Representa una póliza de seguro con toda su información
 * 
 * Migrado desde: POLIZA.cpy (COBOL)
 * Tamaño original: 350 bytes
 */
@Getter
@Builder(toBuilder = true)
public class Poliza {
    
    private final NumeroPoliza numeroPoliza;
    private final TipoPoliza tipoPoliza;
    private final Asegurado asegurado;
    private final DatosPoliza datosPoliza;
    private final Beneficiario beneficiario;
    
    /**
     * Constructor privado para uso del Builder
     */
    private Poliza(NumeroPoliza numeroPoliza, 
                   TipoPoliza tipoPoliza,
                   Asegurado asegurado, 
                   DatosPoliza datosPoliza,
                   Beneficiario beneficiario) {
        this.numeroPoliza = Objects.requireNonNull(numeroPoliza, "Número de póliza no puede ser nulo");
        this.tipoPoliza = Objects.requireNonNull(tipoPoliza, "Tipo de póliza no puede ser nulo");
        this.asegurado = Objects.requireNonNull(asegurado, "Asegurado no puede ser nulo");
        this.datosPoliza = Objects.requireNonNull(datosPoliza, "Datos de póliza no pueden ser nulos");
        this.beneficiario = beneficiario; // Puede ser nulo
    }
    
    /**
     * Actualiza la prima de la póliza
     * @param nuevaPrima Nueva prima calculada
     * @return Nueva instancia de Poliza con la prima actualizada
     */
    public Poliza actualizarPrima(BigDecimal nuevaPrima) {
        DatosPoliza nuevosDatos = datosPoliza.actualizarPrima(nuevaPrima);
        return this.toBuilder()
                .datosPoliza(nuevosDatos)
                .build();
    }
    
    /**
     * Cambia el estado de la póliza
     * @param nuevoEstado Nuevo estado
     * @return Nueva instancia de Poliza con el estado actualizado
     */
    public Poliza cambiarEstado(EstadoPoliza nuevoEstado) {
        DatosPoliza nuevosDatos = datosPoliza.cambiarEstado(nuevoEstado);
        return this.toBuilder()
                .datosPoliza(nuevosDatos)
                .build();
    }
    
    /**
     * Verifica si la póliza está activa
     */
    public boolean estaActiva() {
        return datosPoliza.getEstado() == EstadoPoliza.ACTIVA;
    }
    
    /**
     * Verifica si la póliza está vencida
     */
    public boolean estaVencida() {
        return datosPoliza.getEstado() == EstadoPoliza.VENCIDA;
    }
    
    /**
     * Verifica si la póliza está cancelada
     */
    public boolean estaCancelada() {
        return datosPoliza.getEstado() == EstadoPoliza.CANCELADA;
    }
    
    /**
     * Verifica si la póliza está vigente en una fecha dada
     */
    public boolean estaVigenteEn(LocalDate fecha) {
        return !fecha.isBefore(datosPoliza.getFechaInicio()) &&
               !fecha.isAfter(datosPoliza.getFechaFin());
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Poliza poliza = (Poliza) o;
        return Objects.equals(numeroPoliza, poliza.numeroPoliza);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(numeroPoliza);
    }
    
    @Override
    public String toString() {
        return "Poliza{" +
                "numeroPoliza=" + numeroPoliza +
                ", tipoPoliza=" + tipoPoliza +
                ", estado=" + datosPoliza.getEstado() +
                '}';
    }
}

// Made with Bob
