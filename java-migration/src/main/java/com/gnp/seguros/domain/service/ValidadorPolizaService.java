package com.gnp.seguros.domain.service;

import com.gnp.seguros.domain.exception.ValidationException;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de Dominio: Validador de Pólizas
 * Contiene la lógica de negocio para validar pólizas
 * 
 * Migrado desde: VALIDPOL.cbl (COBOL)
 */
public class ValidadorPolizaService {
    
    private static final BigDecimal SUMA_MAXIMA = new BigDecimal("99999999999.99");
    private static final int ANO_MINIMO_POLIZA = 2000;
    private static final int ANO_MAXIMO_POLIZA = 2050;
    private static final int ANO_MINIMO_NACIMIENTO = 1900;
    
    /**
     * Valida una póliza completa
     * @param poliza Póliza a validar
     * @throws ValidationException si la validación falla
     */
    public void validar(Poliza poliza) {
        List<String> errores = new ArrayList<>();
        
        try {
            validarTipoPoliza(poliza.getTipoPoliza());
        } catch (ValidationException e) {
            errores.add(e.getMessage());
        }
        
        try {
            validarAsegurado(poliza.getAsegurado());
        } catch (ValidationException e) {
            errores.add(e.getMessage());
        }
        
        try {
            validarDatosPoliza(poliza.getDatosPoliza());
        } catch (ValidationException e) {
            errores.add(e.getMessage());
        }
        
        if (!errores.isEmpty()) {
            throw new ValidationException("Errores de validación: " + String.join(", ", errores));
        }
    }
    
    /**
     * Valida el tipo de póliza
     * Migrado desde: VALIDAR-TIPO en VALIDPOL.cbl
     */
    public void validarTipoPoliza(TipoPoliza tipoPoliza) {
        if (tipoPoliza == null) {
            throw new ValidationException("E003", "Tipo de póliza inválido");
        }
    }
    
    /**
     * Valida los datos del asegurado
     * Migrado desde: VALIDAR-ASEGURADO en VALIDPOL.cbl
     */
    public void validarAsegurado(Asegurado asegurado) {
        List<String> errores = new ArrayList<>();
        
        // Validar nombre
        if (asegurado.getNombre() == null || asegurado.getNombre().trim().isEmpty()) {
            errores.add("Nombre del asegurado no puede estar vacío");
        }
        
        // Validar apellido
        if (asegurado.getApellido() == null || asegurado.getApellido().trim().isEmpty()) {
            errores.add("Apellido del asegurado no puede estar vacío");
        }
        
        // Validar RFC
        if (asegurado.getRfc() == null) {
            errores.add("RFC del asegurado no puede ser nulo");
        }
        
        // Validar fecha de nacimiento
        validarFechaNacimiento(asegurado.getFechaNacimiento(), errores);
        
        if (!errores.isEmpty()) {
            throw new ValidationException("E004", "Cliente inválido: " + String.join(", ", errores));
        }
    }
    
    /**
     * Valida la fecha de nacimiento
     * Migrado desde: VALIDAR-ASEGURADO en VALIDPOL.cbl
     */
    private void validarFechaNacimiento(LocalDate fechaNacimiento, List<String> errores) {
        if (fechaNacimiento == null) {
            errores.add("Fecha de nacimiento no puede ser nula");
            return;
        }
        
        int ano = fechaNacimiento.getYear();
        int mes = fechaNacimiento.getMonthValue();
        int dia = fechaNacimiento.getDayOfMonth();
        
        if (ano < ANO_MINIMO_NACIMIENTO || ano > LocalDate.now().getYear()) {
            errores.add("Año de nacimiento inválido: " + ano);
        }
        
        if (mes < 1 || mes > 12) {
            errores.add("Mes de nacimiento inválido: " + mes);
        }
        
        if (dia < 1 || dia > 31) {
            errores.add("Día de nacimiento inválido: " + dia);
        }
        
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            errores.add("Fecha de nacimiento no puede ser futura");
        }
    }
    
    /**
     * Valida los datos de la póliza
     * Migrado desde: VALIDAR-FECHAS y VALIDAR-MONTOS en VALIDPOL.cbl
     */
    public void validarDatosPoliza(DatosPoliza datosPoliza) {
        List<String> errores = new ArrayList<>();
        
        // Validar fechas
        validarFechasPoliza(datosPoliza.getFechaInicio(), datosPoliza.getFechaFin(), errores);
        
        // Validar montos
        validarMontos(datosPoliza.getPrima(), datosPoliza.getSumaAsegurada(), errores);
        
        if (!errores.isEmpty()) {
            throw new ValidationException("E005", "Datos de póliza inválidos: " + String.join(", ", errores));
        }
    }
    
    /**
     * Valida las fechas de la póliza
     * Migrado desde: VALIDAR-FECHAS en VALIDPOL.cbl
     */
    private void validarFechasPoliza(LocalDate fechaInicio, LocalDate fechaFin, List<String> errores) {
        // Validar fecha de inicio
        validarFormatoFecha(fechaInicio, "inicio", errores);
        
        // Validar fecha de fin
        validarFormatoFecha(fechaFin, "fin", errores);
        
        // Validar que fecha fin sea mayor a fecha inicio
        if (fechaInicio != null && fechaFin != null) {
            if (fechaFin.isBefore(fechaInicio) || fechaFin.isEqual(fechaInicio)) {
                errores.add("Fecha de fin debe ser posterior a fecha de inicio");
            }
        }
    }
    
    /**
     * Valida el formato de una fecha
     * Migrado desde: VALIDAR-FORMATO-FECHA en VALIDPOL.cbl
     */
    private void validarFormatoFecha(LocalDate fecha, String tipo, List<String> errores) {
        if (fecha == null) {
            errores.add("Fecha de " + tipo + " no puede ser nula");
            return;
        }
        
        int ano = fecha.getYear();
        int mes = fecha.getMonthValue();
        int dia = fecha.getDayOfMonth();
        
        if (ano < ANO_MINIMO_POLIZA || ano > ANO_MAXIMO_POLIZA) {
            errores.add("Año de " + tipo + " inválido: " + ano + 
                       " (debe estar entre " + ANO_MINIMO_POLIZA + " y " + ANO_MAXIMO_POLIZA + ")");
        }
        
        if (mes < 1 || mes > 12) {
            errores.add("Mes de " + tipo + " inválido: " + mes);
        }
        
        if (dia < 1 || dia > 31) {
            errores.add("Día de " + tipo + " inválido: " + dia);
        }
    }
    
    /**
     * Valida los montos de la póliza
     * Migrado desde: VALIDAR-MONTOS en VALIDPOL.cbl
     */
    private void validarMontos(BigDecimal prima, BigDecimal sumaAsegurada, List<String> errores) {
        // Validar suma asegurada
        if (sumaAsegurada == null) {
            errores.add("Suma asegurada no puede ser nula");
        } else {
            if (sumaAsegurada.compareTo(BigDecimal.ZERO) <= 0) {
                errores.add("Suma asegurada debe ser mayor a cero");
            }
            
            if (sumaAsegurada.compareTo(SUMA_MAXIMA) > 0) {
                errores.add("Suma asegurada excede el máximo permitido: " + SUMA_MAXIMA);
            }
        }
        
        // Validar prima
        if (prima == null) {
            errores.add("Prima no puede ser nula");
        } else {
            if (prima.compareTo(BigDecimal.ZERO) < 0) {
                errores.add("Prima no puede ser negativa");
            }
        }
    }
    
    /**
     * Valida solo los campos requeridos para creación
     */
    public void validarParaCreacion(Poliza poliza) {
        validar(poliza);
        
        // Validaciones adicionales para creación
        if (poliza.getNumeroPoliza() == null) {
            throw new ValidationException("E001", "Número de póliza es requerido");
        }
    }
    
    /**
     * Valida solo los campos requeridos para modificación
     */
    public void validarParaModificacion(Poliza poliza) {
        validar(poliza);
        
        // Validaciones adicionales para modificación
        if (poliza.getNumeroPoliza() == null) {
            throw new ValidationException("E001", "Número de póliza es requerido para modificación");
        }
    }
}

// Made with Bob
