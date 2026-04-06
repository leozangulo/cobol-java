package com.gnp.seguros.domain.service;

import com.gnp.seguros.domain.exception.ValidationException;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ValidadorPolizaService
 * Valida la lógica de negocio migrada desde VALIDPOL.cbl
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Validador Poliza Service Tests")
class ValidadorPolizaServiceTest {
    
    @InjectMocks
    private ValidadorPolizaService validadorPolizaService;
    
    private Poliza polizaValida;
    private Asegurado aseguradoValido;
    private DatosPoliza datosPolizaValidos;
    
    @BeforeEach
    void setUp() {
        aseguradoValido = Asegurado.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .sexo(Sexo.MASCULINO)
                .build();
        
        datosPolizaValidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        polizaValida = Poliza.builder()
                .numeroPoliza(NumeroPoliza.of(1234567890L))
                .tipoPoliza(TipoPoliza.VIDA)
                .asegurado(aseguradoValido)
                .datosPoliza(datosPolizaValidos)
                .build();
    }
    
    @Test
    @DisplayName("Debe validar póliza válida sin errores")
    void debeValidarPolizaValidaSinErrores() {
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validar(polizaValida));
    }
    
    @Test
    @DisplayName("Debe rechazar tipo de póliza nulo")
    void debeRechazarTipoPolizaNulo() {
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarTipoPoliza(null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Tipo de póliza inválido");
    }
    
    @Test
    @DisplayName("Debe validar tipo de póliza válido")
    void debeValidarTipoPolizaValido() {
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarTipoPoliza(TipoPoliza.VIDA));
        assertDoesNotThrow(() -> validadorPolizaService.validarTipoPoliza(TipoPoliza.AUTO));
        assertDoesNotThrow(() -> validadorPolizaService.validarTipoPoliza(TipoPoliza.DAÑOS));
    }
    
    @Test
    @DisplayName("Debe rechazar asegurado con nombre vacío")
    void debeRechazarAseguradoConNombreVacio() {
        // Given
        Asegurado aseguradoInvalido = Asegurado.builder()
                .nombre("   ") // Nombre vacío
                .apellido("Pérez")
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .sexo(Sexo.MASCULINO)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarAsegurado(aseguradoInvalido))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Cliente inválido");
    }
    
    @Test
    @DisplayName("Debe rechazar asegurado con apellido vacío")
    void debeRechazarAseguradoConApellidoVacio() {
        // Given
        Asegurado aseguradoInvalido = Asegurado.builder()
                .nombre("Juan")
                .apellido("") // Apellido vacío
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .sexo(Sexo.MASCULINO)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarAsegurado(aseguradoInvalido))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Cliente inválido");
    }
    
    @Test
    @DisplayName("Debe rechazar fecha de nacimiento futura")
    void debeRechazarFechaNacimientoFutura() {
        // Given
        Asegurado aseguradoInvalido = Asegurado.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.now().plusDays(1)) // Fecha futura
                .sexo(Sexo.MASCULINO)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarAsegurado(aseguradoInvalido))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Cliente inválido");
    }
    
    @Test
    @DisplayName("Debe rechazar fecha de nacimiento anterior a 1900")
    void debeRechazarFechaNacimientoAntigua() {
        // Given
        Asegurado aseguradoInvalido = Asegurado.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.of(1899, 12, 31)) // Antes de 1900
                .sexo(Sexo.MASCULINO)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarAsegurado(aseguradoInvalido))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Cliente inválido");
    }
    
    @Test
    @DisplayName("Debe rechazar fecha de fin anterior a fecha de inicio")
    void debeRechazarFechaFinAnteriorAInicio() {
        // Given
        DatosPoliza datosInvalidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2025, 1, 1))
                .fechaFin(LocalDate.of(2024, 1, 1)) // Fin antes de inicio
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarDatosPoliza(datosInvalidos))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Datos de póliza inválidos");
    }
    
    @Test
    @DisplayName("Debe rechazar fecha de inicio fuera del rango permitido")
    void debeRechazarFechaInicioFueraDeRango() {
        // Given
        DatosPoliza datosInvalidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(1999, 1, 1)) // Antes de 2000
                .fechaFin(LocalDate.of(2000, 1, 1))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarDatosPoliza(datosInvalidos))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Datos de póliza inválidos");
    }
    
    @Test
    @DisplayName("Debe rechazar suma asegurada cero o negativa")
    void debeRechazarSumaAseguradaInvalida() {
        // Given
        DatosPoliza datosInvalidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(BigDecimal.ZERO) // Suma cero
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarDatosPoliza(datosInvalidos))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Datos de póliza inválidos");
    }
    
    @Test
    @DisplayName("Debe rechazar suma asegurada que excede el máximo")
    void debeRechazarSumaAseguradaExcesiva() {
        // Given
        DatosPoliza datosInvalidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("100000000000.00")) // Excede máximo
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarDatosPoliza(datosInvalidos))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Datos de póliza inválidos");
    }
    
    @Test
    @DisplayName("Debe rechazar prima negativa")
    void debeRechazarPrimaNegativa() {
        // Given
        DatosPoliza datosInvalidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(new BigDecimal("-100.00")) // Prima negativa
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarDatosPoliza(datosInvalidos))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Datos de póliza inválidos");
    }
    
    @Test
    @DisplayName("Debe validar póliza para creación")
    void debeValidarPolizaParaCreacion() {
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarParaCreacion(polizaValida));
    }
    
    @Test
    @DisplayName("Debe rechazar creación sin número de póliza")
    void debeRechazarCreacionSinNumeroPoliza() {
        // Given
        Poliza polizaSinNumero = Poliza.builder()
                .numeroPoliza(null) // Sin número
                .tipoPoliza(TipoPoliza.VIDA)
                .asegurado(aseguradoValido)
                .datosPoliza(datosPolizaValidos)
                .build();
        
        // When & Then
        assertThatThrownBy(() -> validadorPolizaService.validarParaCreacion(polizaSinNumero))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Número de póliza es requerido");
    }
    
    @Test
    @DisplayName("Debe validar póliza para modificación")
    void debeValidarPolizaParaModificacion() {
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarParaModificacion(polizaValida));
    }
    
    @Test
    @DisplayName("Debe validar fechas dentro del rango permitido")
    void debeValidarFechasDentroDelRango() {
        // Given
        DatosPoliza datosValidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 6, 15))
                .fechaFin(LocalDate.of(2025, 6, 15))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarDatosPoliza(datosValidos));
    }
    
    @Test
    @DisplayName("Debe validar suma asegurada en el límite máximo")
    void debeValidarSumaAseguradaEnLimiteMaximo() {
        // Given
        DatosPoliza datosValidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(new BigDecimal("1000.00"))
                .sumaAsegurada(new BigDecimal("99999999999.99")) // Máximo permitido
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarDatosPoliza(datosValidos));
    }
    
    @Test
    @DisplayName("Debe validar prima cero")
    void debeValidarPrimaCero() {
        // Given
        DatosPoliza datosValidos = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(BigDecimal.ZERO) // Prima cero es válida
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        // When & Then
        assertDoesNotThrow(() -> validadorPolizaService.validarDatosPoliza(datosValidos));
    }
}

// Made with Bob
