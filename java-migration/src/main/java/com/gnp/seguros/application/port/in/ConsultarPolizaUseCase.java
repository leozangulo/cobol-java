package com.gnp.seguros.application.port.in;

import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.NumeroPoliza;

import java.util.Optional;

/**
 * Puerto de entrada: Caso de uso para consultar pólizas
 * Migrado desde: POLMAIN.cbl - Operación '01' (CONSULTAR-POLIZA)
 */
public interface ConsultarPolizaUseCase {
    
    /**
     * Consulta una póliza por su número
     * 
     * Proceso:
     * 1. Busca la póliza en el repositorio
     * 2. Recalcula la prima (para verificar)
     * 3. Retorna la póliza
     * 
     * @param numeroPoliza Número de póliza a consultar
     * @return Optional con la póliza si existe
     */
    Optional<Poliza> consultar(NumeroPoliza numeroPoliza);
}

// Made with Bob
