package com.gnp.seguros.application.port.in;

import com.gnp.seguros.domain.model.Poliza;

/**
 * Puerto de entrada: Caso de uso para modificar pólizas
 * Migrado desde: POLMAIN.cbl - Operación '03' (MODIFICAR-POLIZA)
 */
public interface ModificarPolizaUseCase {
    
    /**
     * Modifica una póliza existente
     * 
     * Proceso:
     * 1. Verifica que la póliza existe
     * 2. Valida los nuevos datos
     * 3. Recalcula la prima
     * 4. Actualiza en el repositorio
     * 5. Registra auditoría
     * 
     * @param poliza Póliza con los datos actualizados
     * @return Póliza modificada
     * @throws com.gnp.seguros.domain.exception.ValidationException si los datos son inválidos
     * @throws PolizaNoEncontradaException si la póliza no existe
     */
    Poliza modificar(Poliza poliza);
}

// Made with Bob
