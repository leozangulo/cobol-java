package com.gnp.seguros.application.service;

import com.gnp.seguros.application.port.in.ConsultarPolizaUseCase;
import com.gnp.seguros.application.port.in.CrearPolizaUseCase;
import com.gnp.seguros.application.port.in.EliminarPolizaUseCase;
import com.gnp.seguros.application.port.in.ModificarPolizaUseCase;
import com.gnp.seguros.application.port.out.PolizaRepository;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.service.CalculadoraPrimaService;
import com.gnp.seguros.domain.service.ValidadorPolizaService;
import com.gnp.seguros.domain.valueobject.NumeroPoliza;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Servicio de Aplicación: Orquesta los casos de uso de pólizas
 * Implementa todos los puertos de entrada (use cases)
 * 
 * Migrado desde: POLMAIN.cbl (COBOL)
 * 
 * Este servicio:
 * - Coordina entre dominio e infraestructura
 * - NO contiene lógica de negocio (está en el dominio)
 * - Orquesta llamadas a servicios de dominio y repositorios
 */
public class PolizaService implements 
        CrearPolizaUseCase,
        ConsultarPolizaUseCase,
        ModificarPolizaUseCase,
        EliminarPolizaUseCase {
    
    private final PolizaRepository polizaRepository;
    private final ValidadorPolizaService validadorPolizaService;
    private final CalculadoraPrimaService calculadoraPrimaService;
    
    public PolizaService(PolizaRepository polizaRepository,
                         ValidadorPolizaService validadorPolizaService,
                         CalculadoraPrimaService calculadoraPrimaService) {
        this.polizaRepository = polizaRepository;
        this.validadorPolizaService = validadorPolizaService;
        this.calculadoraPrimaService = calculadoraPrimaService;
    }
    
    /**
     * Crea una nueva póliza
     * Migrado desde: POLMAIN.cbl - CREAR-POLIZA (Operación '02')
     */
    @Override
    public Poliza crear(Poliza poliza) {
        // 1. Validar datos (VALIDPOL)
        validadorPolizaService.validarParaCreacion(poliza);
        
        // 2. Verificar que no existe
        if (polizaRepository.existsById(poliza.getNumeroPoliza())) {
            throw new PolizaDuplicadaException(
                    "Ya existe una póliza con el número: " + poliza.getNumeroPoliza());
        }
        
        // 3. Calcular prima (CALCPRIM)
        BigDecimal primaCalculada = calculadoraPrimaService.calcularPrima(poliza);
        Poliza polizaConPrima = poliza.actualizarPrima(primaCalculada);
        
        // 4. Guardar en repositorio (VSAM + DB2)
        Poliza polizaGuardada = polizaRepository.save(polizaConPrima);
        
        // 5. Registrar auditoría (implícito en el repositorio)
        
        return polizaGuardada;
    }
    
    /**
     * Consulta una póliza por su número
     * Migrado desde: POLMAIN.cbl - CONSULTAR-POLIZA (Operación '01')
     */
    @Override
    public Optional<Poliza> consultar(NumeroPoliza numeroPoliza) {
        // 1. Buscar en repositorio (VSAM)
        Optional<Poliza> polizaOpt = polizaRepository.findById(numeroPoliza);
        
        // 2. Si existe, recalcular prima para verificación (CALCPRIM)
        return polizaOpt.map(calculadoraPrimaService::recalcularPrima);
    }
    
    /**
     * Modifica una póliza existente
     * Migrado desde: POLMAIN.cbl - MODIFICAR-POLIZA (Operación '03')
     */
    @Override
    public Poliza modificar(Poliza poliza) {
        // 1. Verificar que existe
        if (!polizaRepository.existsById(poliza.getNumeroPoliza())) {
            throw new PolizaNoEncontradaException(
                    "No existe una póliza con el número: " + poliza.getNumeroPoliza());
        }
        
        // 2. Validar datos (VALIDPOL)
        validadorPolizaService.validarParaModificacion(poliza);
        
        // 3. Recalcular prima (CALCPRIM)
        BigDecimal primaCalculada = calculadoraPrimaService.calcularPrima(poliza);
        Poliza polizaConPrima = poliza.actualizarPrima(primaCalculada);
        
        // 4. Actualizar en repositorio (VSAM + DB2)
        Poliza polizaActualizada = polizaRepository.save(polizaConPrima);
        
        // 5. Registrar auditoría (implícito en el repositorio)
        
        return polizaActualizada;
    }
    
    /**
     * Elimina una póliza
     * Migrado desde: POLMAIN.cbl - ELIMINAR-POLIZA (Operación '04')
     */
    @Override
    public void eliminar(NumeroPoliza numeroPoliza) {
        // 1. Verificar que existe
        if (!polizaRepository.existsById(numeroPoliza)) {
            throw new PolizaNoEncontradaException(
                    "No existe una póliza con el número: " + numeroPoliza);
        }
        
        // 2. Eliminar del repositorio (VSAM + DB2)
        polizaRepository.delete(numeroPoliza);
        
        // 3. Registrar auditoría (implícito en el repositorio)
    }
    
    /**
     * Excepción cuando se intenta crear una póliza duplicada
     */
    public static class PolizaDuplicadaException extends RuntimeException {
        public PolizaDuplicadaException(String message) {
            super(message);
        }
    }
    
    /**
     * Excepción cuando no se encuentra una póliza
     */
    public static class PolizaNoEncontradaException extends RuntimeException {
        public PolizaNoEncontradaException(String message) {
            super(message);
        }
    }
}

// Made with Bob
