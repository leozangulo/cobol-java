package com.gnp.seguros.domain.service;

import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.Asegurado;
import com.gnp.seguros.domain.valueobject.TipoPoliza;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Servicio de Dominio: Calculadora de Primas
 * Contiene la lógica de negocio para calcular primas de seguros
 * 
 * Migrado desde: CALCPRIM.cbl (COBOL)
 * 
 * Fórmula:
 * Prima Base = (Suma Asegurada × 0.001) × Factor Edad × Factor Tipo × Factor Sexo
 * Prima Final = Prima Base + Recargos - Descuentos
 */
public class CalculadoraPrimaService {
    
    private static final BigDecimal TASA_BASE = new BigDecimal("0.001");
    private static final BigDecimal RECARGO_EDAD_MAYOR = new BigDecimal("0.15"); // 15%
    private static final BigDecimal RECARGO_TIPO_DANOS = new BigDecimal("0.10"); // 10%
    private static final BigDecimal DESCUENTO_SUMA_ALTA = new BigDecimal("0.05"); // 5%
    private static final BigDecimal SUMA_DESCUENTO_MINIMA = new BigDecimal("1000000");
    private static final int EDAD_RECARGO = 60;
    
    /**
     * Calcula la prima de una póliza
     * @param poliza Póliza a calcular
     * @return Prima calculada
     */
    public BigDecimal calcularPrima(Poliza poliza) {
        return calcularPrima(
                poliza.getAsegurado(),
                poliza.getTipoPoliza(),
                poliza.getDatosPoliza().getSumaAsegurada()
        );
    }
    
    /**
     * Calcula la prima con parámetros individuales
     * @param asegurado Asegurado
     * @param tipoPoliza Tipo de póliza
     * @param sumaAsegurada Suma asegurada
     * @return Prima calculada
     */
    public BigDecimal calcularPrima(Asegurado asegurado, 
                                    TipoPoliza tipoPoliza, 
                                    BigDecimal sumaAsegurada) {
        
        int edad = asegurado.calcularEdad();
        
        // Obtener factores
        BigDecimal factorEdad = obtenerFactorEdad(edad);
        BigDecimal factorTipo = BigDecimal.valueOf(tipoPoliza.getFactorBase());
        BigDecimal factorSexo = BigDecimal.valueOf(asegurado.getSexo().getFactorPrima());
        
        // Calcular prima base
        BigDecimal primaBase = calcularPrimaBase(sumaAsegurada, factorEdad, factorTipo, factorSexo);
        
        // Aplicar ajustes (recargos y descuentos)
        BigDecimal recargos = calcularRecargos(primaBase, edad, tipoPoliza);
        BigDecimal descuentos = calcularDescuentos(primaBase, sumaAsegurada);
        
        // Prima final
        BigDecimal primaFinal = primaBase.add(recargos).subtract(descuentos);
        
        return primaFinal.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Obtiene el factor de edad según rangos
     * Migrado desde: OBTENER-FACTORES en CALCPRIM.cbl
     */
    private BigDecimal obtenerFactorEdad(int edad) {
        if (edad < 18) {
            return new BigDecimal("0.5000");
        } else if (edad < 25) {
            return new BigDecimal("0.8000");
        } else if (edad < 35) {
            return new BigDecimal("1.0000");
        } else if (edad < 45) {
            return new BigDecimal("1.3000");
        } else if (edad < 55) {
            return new BigDecimal("1.8000");
        } else if (edad < 65) {
            return new BigDecimal("2.5000");
        } else {
            return new BigDecimal("3.5000");
        }
    }
    
    /**
     * Calcula la prima base
     * Migrado desde: CALCULAR-PRIMA-BASE en CALCPRIM.cbl
     */
    private BigDecimal calcularPrimaBase(BigDecimal sumaAsegurada,
                                         BigDecimal factorEdad,
                                         BigDecimal factorTipo,
                                         BigDecimal factorSexo) {
        return sumaAsegurada
                .multiply(TASA_BASE)
                .multiply(factorEdad)
                .multiply(factorTipo)
                .multiply(factorSexo);
    }
    
    /**
     * Calcula los recargos aplicables
     * Migrado desde: APLICAR-AJUSTES en CALCPRIM.cbl
     */
    private BigDecimal calcularRecargos(BigDecimal primaBase, 
                                        int edad, 
                                        TipoPoliza tipoPoliza) {
        BigDecimal recargos = BigDecimal.ZERO;
        
        // Recargo por edad mayor a 60 años (+15%)
        if (edad > EDAD_RECARGO) {
            BigDecimal recargoEdad = primaBase.multiply(RECARGO_EDAD_MAYOR);
            recargos = recargos.add(recargoEdad);
        }
        
        // Recargo por tipo de póliza de daños (+10%)
        if (tipoPoliza == TipoPoliza.DAÑOS) {
            BigDecimal recargoTipo = primaBase.multiply(RECARGO_TIPO_DANOS);
            recargos = recargos.add(recargoTipo);
        }
        
        return recargos;
    }
    
    /**
     * Calcula los descuentos aplicables
     * Migrado desde: APLICAR-AJUSTES en CALCPRIM.cbl
     */
    private BigDecimal calcularDescuentos(BigDecimal primaBase, 
                                          BigDecimal sumaAsegurada) {
        BigDecimal descuentos = BigDecimal.ZERO;
        
        // Descuento por suma asegurada mayor a $1,000,000 (-5%)
        if (sumaAsegurada.compareTo(SUMA_DESCUENTO_MINIMA) > 0) {
            descuentos = primaBase.multiply(DESCUENTO_SUMA_ALTA);
        }
        
        return descuentos;
    }
    
    /**
     * Recalcula la prima de una póliza existente
     * Útil para actualizaciones o consultas
     */
    public Poliza recalcularPrima(Poliza poliza) {
        BigDecimal nuevaPrima = calcularPrima(poliza);
        return poliza.actualizarPrima(nuevaPrima);
    }
}

// Made with Bob
