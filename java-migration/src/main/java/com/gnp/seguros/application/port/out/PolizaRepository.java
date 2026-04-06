package com.gnp.seguros.application.port.out;

import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.EstadoPoliza;
import com.gnp.seguros.domain.valueobject.NumeroPoliza;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: Repositorio de Pólizas
 * Define el contrato para persistencia de pólizas
 * 
 * Este puerto será implementado por adaptadores de infraestructura:
 * - JPA/Hibernate
 * - MongoDB
 * - Archivos VSAM
 * - etc.
 */
public interface PolizaRepository {
    
    /**
     * Guarda una póliza (crear o actualizar)
     * @param poliza Póliza a guardar
     * @return Póliza guardada
     */
    Poliza save(Poliza poliza);
    
    /**
     * Busca una póliza por su número
     * @param numeroPoliza Número de póliza
     * @return Optional con la póliza si existe
     */
    Optional<Poliza> findById(NumeroPoliza numeroPoliza);
    
    /**
     * Elimina una póliza
     * @param numeroPoliza Número de póliza a eliminar
     */
    void delete(NumeroPoliza numeroPoliza);
    
    /**
     * Verifica si existe una póliza
     * @param numeroPoliza Número de póliza
     * @return true si existe
     */
    boolean existsById(NumeroPoliza numeroPoliza);
    
    /**
     * Obtiene todas las pólizas
     * @return Lista de todas las pólizas
     */
    List<Poliza> findAll();
    
    /**
     * Busca pólizas por estado
     * @param estado Estado de la póliza
     * @return Lista de pólizas con ese estado
     */
    List<Poliza> findByEstado(EstadoPoliza estado);
    
    /**
     * Busca pólizas activas
     * @return Lista de pólizas activas
     */
    default List<Poliza> findActivas() {
        return findByEstado(EstadoPoliza.ACTIVA);
    }
    
    /**
     * Cuenta el total de pólizas
     * @return Número total de pólizas
     */
    long count();
    
    /**
     * Cuenta pólizas por estado
     * @param estado Estado de la póliza
     * @return Número de pólizas con ese estado
     */
    long countByEstado(EstadoPoliza estado);
}

// Made with Bob
