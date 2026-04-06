package com.gnp.seguros.application.port.in;

import com.gnp.seguros.domain.valueobject.NumeroPoliza;

/**
 * Puerto de entrada: Caso de uso para eliminar pólizas
 * Migrado desde: POLMAIN.cbl - Operación '04' (ELIMINAR-POLIZA)
 */
public interface EliminarPolizaUseCase {
    
    /**
     * Elimina una póliza
     * 
     * Proceso:
     * 1. Verifica que la póliza existe
     * 2. Elimina del repositorio
     * 3. Registra auditoría
     * 
     * @param numeroPoliza Número de póliza a eliminar
     * @throws PolizaNoEncontradaException si la póliza no existe
     */
    void eliminar(NumeroPoliza numeroPoliza);
}

// Made with Bob
