package com.gnp.seguros.domain.service;

import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CalculadoraPrimaService
 * Valida la lógica de negocio migrada desde CALCPRIM.cbl
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Calcul adora Prima Service Tests")
class CalculadoraPrimaServiceTest {
    
    @InjectMocks
    private CalculadoraPrimaService calculadoraPrimaService;
    
    private Asegurado aseguradoJoven;
    private Asegurado aseguradoMayor;
    private Asegurado aseguradoMasculino;
    private Asegurado aseguradoFemenino;
    
    @BeforeEach
    void setUp() {
        // Asegurado joven (25 años)
        aseguradoJoven = Asegurado.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .rfc(RFC.of("PERJ990101ABC"))
                .fechaNacimiento(LocalDate.now().minusYears(25))
                .sexo(Sexo.MASCULINO)
                .build();
        
        // Asegurado mayor (65 años)
        aseguradoMayor = Asegurado.builder()
                .nombre("María")
                .apellido("González")
                .rfc(RFC.of("GOMA590101DEF"))
                .fechaNacimiento(LocalDate.now().minusYears(65))
                .sexo(Sexo.FEMENINO)
                .build();
        
        // Asegurado masculino (35 años)
        aseguradoMasculino = Asegurado.builder()
                .nombre("Carlos")
                .apellido("López")
                .rfc(RFC.of("LOPC890101GHI"))
                .fechaNacimiento(LocalDate.now().minusYears(35))
                .sexo(Sexo.MASCULINO)
                .build();
        
        // Asegurado femenino (35 años)
        aseguradoFemenino = Asegurado.builder()
                .nombre("Ana")
                .apellido("Martínez")
                .rfc(RFC.of("MARA890101JKL"))
                .fechaNacimiento(LocalDate.now().minusYears(35))
                .sexo(Sexo.FEMENINO)
                .build();
    }
    
    @Test
    @DisplayName("Debe calcular prima base correctamente para asegurado joven")
    void debeCalcularPrimaBaseParaAseguradoJoven() {
        // Given
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("100000.00");
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoJoven, tipoVida, sumaAsegurada);
        
        // Then
        // Prima esperada: 100000 * 0.001 * 0.8000 (edad 25) * 1.0000 (vida) * 1.1000 (masculino)
        BigDecimal primaEsperada = new BigDecimal("88.00");
        assertThat(prima).isEqualByComparingTo(primaEsperada);
    }
    
    @Test
    @DisplayName("Debe aplicar recargo por edad mayor a 60 años")
    void debeAplicarRecargoEdadMayor() {
        // Given
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("100000.00");
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoMayor, tipoVida, sumaAsegurada);
        
        // Then
        // Prima base: 100000 * 0.001 * 3.5000 (edad 65) * 1.0000 (vida) * 1.0000 (femenino) = 350.00
        // Recargo 15%: 350.00 * 0.15 = 52.50
        // Prima total: 350.00 + 52.50 = 402.50
        BigDecimal primaEsperada = new BigDecimal("402.50");
        assertThat(prima).isEqualByComparingTo(primaEsperada);
    }
    
    @Test
    @DisplayName("Debe aplicar recargo por tipo de póliza de daños")
    void debeAplicarRecargoTipoDanos() {
        // Given
        TipoPoliza tipoDanos = TipoPoliza.DAÑOS;
        BigDecimal sumaAsegurada = new BigDecimal("100000.00");
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoMasculino, tipoDanos, sumaAsegurada);
        
        // Then
        // Prima base: 100000 * 0.001 * 1.0000 (edad 35) * 2.0000 (daños) * 1.1000 (masculino) = 220.00
        // Recargo 10%: 220.00 * 0.10 = 22.00
        // Prima total: 220.00 + 22.00 = 242.00
        BigDecimal primaEsperada = new BigDecimal("242.00");
        assertThat(prima).isEqualByComparingTo(primaEsperada);
    }
    
    @Test
    @DisplayName("Debe aplicar descuento por suma asegurada alta")
    void debeAplicarDescuentoSumaAlta() {
        // Given
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("2000000.00"); // Mayor a 1,000,000
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoFemenino, tipoVida, sumaAsegurada);
        
        // Then
        // Prima base: 2000000 * 0.001 * 1.0000 (edad 35) * 1.0000 (vida) * 1.0000 (femenino) = 2000.00
        // Descuento 5%: 2000.00 * 0.05 = 100.00
        // Prima total: 2000.00 - 100.00 = 1900.00
        BigDecimal primaEsperada = new BigDecimal("1900.00");
        assertThat(prima).isEqualByComparingTo(primaEsperada);
    }
    
    @Test
    @DisplayName("Debe aplicar múltiples ajustes correctamente")
    void debeAplicarMultiplesAjustes() {
        // Given - Asegurado mayor con póliza de daños y suma alta
        TipoPoliza tipoDanos = TipoPoliza.DAÑOS;
        BigDecimal sumaAsegurada = new BigDecimal("1500000.00");
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoMayor, tipoDanos, sumaAsegurada);
        
        // Then
        // Prima base: 1500000 * 0.001 * 3.5000 (edad 65) * 2.0000 (daños) * 1.0000 (femenino) = 10500.00
        // Recargo edad 15%: 10500.00 * 0.15 = 1575.00
        // Recargo tipo 10%: 10500.00 * 0.10 = 1050.00
        // Descuento suma 5%: 10500.00 * 0.05 = 525.00
        // Prima total: 10500.00 + 1575.00 + 1050.00 - 525.00 = 12600.00
        BigDecimal primaEsperada = new BigDecimal("12600.00");
        assertThat(prima).isEqualByComparingTo(primaEsperada);
    }
    
    @Test
    @DisplayName("Debe calcular prima para diferentes rangos de edad")
    void debeCalcularPrimaParaDiferentesEdades() {
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("100000.00");
        
        // Menor de 18 años (factor 0.5000)
        Asegurado menor = crearAseguradoConEdad(17);
        BigDecimal primaMenor = calculadoraPrimaService.calcularPrima(menor, tipoVida, sumaAsegurada);
        assertThat(primaMenor).isEqualByComparingTo(new BigDecimal("55.00")); // 100000*0.001*0.5*1.0*1.1
        
        // 18-24 años (factor 0.8000)
        Asegurado joven = crearAseguradoConEdad(20);
        BigDecimal primaJoven = calculadoraPrimaService.calcularPrima(joven, tipoVida, sumaAsegurada);
        assertThat(primaJoven).isEqualByComparingTo(new BigDecimal("88.00")); // 100000*0.001*0.8*1.0*1.1
        
        // 25-34 años (factor 1.0000)
        Asegurado adultoJoven = crearAseguradoConEdad(30);
        BigDecimal primaAdultoJoven = calculadoraPrimaService.calcularPrima(adultoJoven, tipoVida, sumaAsegurada);
        assertThat(primaAdultoJoven).isEqualByComparingTo(new BigDecimal("110.00")); // 100000*0.001*1.0*1.0*1.1
    }
    
    @Test
    @DisplayName("Debe calcular prima diferente por sexo")
    void debeCalcularPrimaDiferentePorSexo() {
        // Given
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("100000.00");
        
        // When
        BigDecimal primaMasculino = calculadoraPrimaService.calcularPrima(
                aseguradoMasculino, tipoVida, sumaAsegurada);
        BigDecimal primaFemenino = calculadoraPrimaService.calcularPrima(
                aseguradoFemenino, tipoVida, sumaAsegurada);
        
        // Then
        // Masculino: factor 1.1000, Femenino: factor 1.0000
        assertThat(primaMasculino).isGreaterThan(primaFemenino);
        
        BigDecimal primaEsperadaMasculino = new BigDecimal("110.00"); // 100000*0.001*1.0*1.0*1.1
        BigDecimal primaEsperadaFemenino = new BigDecimal("100.00");  // 100000*0.001*1.0*1.0*1.0
        
        assertThat(primaMasculino).isEqualByComparingTo(primaEsperadaMasculino);
        assertThat(primaFemenino).isEqualByComparingTo(primaEsperadaFemenino);
    }
    
    @Test
    @DisplayName("Debe recalcular prima de póliza existente")
    void debeRecalcularPrimaPolizaExistente() {
        // Given
        Poliza poliza = crearPolizaCompleta();
        
        // When
        Poliza polizaRecalculada = calculadoraPrimaService.recalcularPrima(poliza);
        
        // Then
        assertThat(polizaRecalculada).isNotSameAs(poliza);
        assertThat(polizaRecalculada.getDatosPoliza().getPrima()).isNotNull();
        assertThat(polizaRecalculada.getDatosPoliza().getPrima()).isPositive();
    }
    
    @Test
    @DisplayName("Debe redondear prima a 2 decimales")
    void debeRedondearPrimaADosDecimales() {
        // Given
        TipoPoliza tipoVida = TipoPoliza.VIDA;
        BigDecimal sumaAsegurada = new BigDecimal("123456.78");
        
        // When
        BigDecimal prima = calculadoraPrimaService.calcularPrima(
                aseguradoFemenino, tipoVida, sumaAsegurada);
        
        // Then
        assertThat(prima.scale()).isEqualTo(2);
        assertThat(prima.setScale(2, RoundingMode.HALF_UP)).isEqualByComparingTo(prima);
    }
    
    // Métodos auxiliares
    private Asegurado crearAseguradoConEdad(int edad) {
        return Asegurado.builder()
                .nombre("Test")
                .apellido("Usuario")
                .rfc(RFC.of("TEST901010ABC"))
                .fechaNacimiento(LocalDate.now().minusYears(edad))
                .sexo(Sexo.MASCULINO)
                .build();
    }
    
    private Poliza crearPolizaCompleta() {
        DatosPoliza datosPoliza = DatosPoliza.builder()
                .fechaInicio(LocalDate.now())
                .fechaFin(LocalDate.now().plusYears(1))
                .prima(BigDecimal.ZERO) // Se recalculará
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        return Poliza.builder()
                .numeroPoliza(NumeroPoliza.of(1234567890L))
                .tipoPoliza(TipoPoliza.VIDA)
                .asegurado(aseguradoFemenino)
                .datosPoliza(datosPoliza)
                .build();
    }
}

// Made with Bob
