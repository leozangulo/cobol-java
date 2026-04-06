package com.gnp.seguros.application.port.in;

import com.gnp.seguros.domain.model.Poliza;

/**
 * Puerto de entrada: Caso de uso para crear pólizas
 * Migrado desde: POLMAIN.cbl - Operación '02' (CREAR-POLIZA)
 */
public interface CrearPolizaUseCase {
    
    /**
     * Crea una nueva póliza
     * 
     * Proceso:
     * 1. Valida los datos de la póliza
     * 2. Calcula la prima
     * 3. Guarda en el repositorio
     * 4. Registra auditoría
     * 
     * @param poliza Póliza a crear
     * @return Póliza creada con prima calculada
     * @throws com.gnp.seguros.domain.exception.ValidationException si los datos son inválidos
     * @throws PolizaDuplicadaException si ya existe una póliza con ese número
     */
    Poliza crear(Poliza poliza);
}

// Made with Bob
