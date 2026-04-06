package com.gnp.seguros.application.service;

import com.gnp.seguros.application.port.out.PolizaRepository;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.service.CalculadoraPrimaService;
import com.gnp.seguros.domain.service.ValidadorPolizaService;
import com.gnp.seguros.domain.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para PolizaService
 * Usa Mockito para simular dependencias (repositorio y servicios de dominio)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Poliza Service Tests")
class PolizaServiceTest {
    
    @Mock
    private PolizaRepository polizaRepository;
    
    @Mock
    private ValidadorPolizaService validadorPolizaService;
    
    @Mock
    private CalculadoraPrimaService calculadoraPrimaService;
    
    @InjectMocks
    private PolizaService polizaService;
    
    private Poliza polizaValida;
    private NumeroPoliza numeroPoliza;
    
    @BeforeEach
    void setUp() {
        numeroPoliza = NumeroPoliza.of(1234567890L);
        
        Asegurado asegurado = Asegurado.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .rfc(RFC.of("PERJ900101ABC"))
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .sexo(Sexo.MASCULINO)
                .build();
        
        DatosPoliza datosPoliza = DatosPoliza.builder()
                .fechaInicio(LocalDate.of(2024, 1, 1))
                .fechaFin(LocalDate.of(2025, 1, 1))
                .prima(BigDecimal.ZERO) // Se calculará
                .sumaAsegurada(new BigDecimal("100000.00"))
                .estado(EstadoPoliza.ACTIVA)
                .numeroAgente(123456L)
                .build();
        
        polizaValida = Poliza.builder()
                .numeroPoliza(numeroPoliza)
                .tipoPoliza(TipoPoliza.VIDA)
                .asegurado(asegurado)
                .datosPoliza(datosPoliza)
                .build();
    }
    
    @Test
    @DisplayName("Debe crear póliza correctamente")
    void debeCrearPolizaCorrectamente() {
        // Given
        BigDecimal primaCalculada = new BigDecimal("1000.00");
        Poliza polizaConPrima = polizaValida.actualizarPrima(primaCalculada);
        
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(false);
        when(calculadoraPrimaService.calcularPrima(any(Poliza.class))).thenReturn(primaCalculada);
        when(polizaRepository.save(any(Poliza.class))).thenReturn(polizaConPrima);
        
        // When
        Poliza resultado = polizaService.crear(polizaValida);
        
        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getDatosPoliza().getPrima()).isEqualByComparingTo(primaCalculada);
        
        // Verify interactions
        verify(validadorPolizaService).validarParaCreacion(polizaValida);
        verify(polizaRepository).existsById(numeroPoliza);
        verify(calculadoraPrimaService).calcularPrima(any(Poliza.class));
        verify(polizaRepository).save(any(Poliza.class));
    }
    
    @Test
    @DisplayName("Debe lanzar excepción al crear póliza duplicada")
    void debeLanzarExcepcionAlCrearPolizaDuplicada() {
        // Given
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(true);
        
        // When & Then
        assertThatThrownBy(() -> polizaService.crear(polizaValida))
                .isInstanceOf(PolizaService.PolizaDuplicadaException.class)
                .hasMessageContaining("Ya existe una póliza");
        
        // Verify
        verify(validadorPolizaService).validarParaCreacion(polizaValida);
        verify(polizaRepository).existsById(numeroPoliza);
        verify(calculadoraPrimaService, never()).calcularPrima(any());
        verify(polizaRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Debe consultar póliza existente")
    void debeConsultarPolizaExistente() {
        // Given
        when(polizaRepository.findById(numeroPoliza)).thenReturn(Optional.of(polizaValida));
        when(calculadoraPrimaService.recalcularPrima(polizaValida)).thenReturn(polizaValida);
        
        // When
        Optional<Poliza> resultado = polizaService.consultar(numeroPoliza);
        
        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNumeroPoliza()).isEqualTo(numeroPoliza);
        
        // Verify
        verify(polizaRepository).findById(numeroPoliza);
        verify(calculadoraPrimaService).recalcularPrima(polizaValida);
    }
    
    @Test
    @DisplayName("Debe retornar empty al consultar póliza inexistente")
    void debeRetornarEmptyAlConsultarPolizaInexistente() {
        // Given
        when(polizaRepository.findById(numeroPoliza)).thenReturn(Optional.empty());
        
        // When
        Optional<Poliza> resultado = polizaService.consultar(numeroPoliza);
        
        // Then
        assertThat(resultado).isEmpty();
        
        // Verify
        verify(polizaRepository).findById(numeroPoliza);
        verify(calculadoraPrimaService, never()).recalcularPrima(any());
    }
    
    @Test
    @DisplayName("Debe modificar póliza existente")
    void debeModificarPolizaExistente() {
        // Given
        BigDecimal nuevaPrima = new BigDecimal("1500.00");
        Poliza polizaModificada = polizaValida.actualizarPrima(nuevaPrima);
        
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(true);
        when(calculadoraPrimaService.calcularPrima(any(Poliza.class))).thenReturn(nuevaPrima);
        when(polizaRepository.save(any(Poliza.class))).thenReturn(polizaModificada);
        
        // When
        Poliza resultado = polizaService.modificar(polizaValida);
        
        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getDatosPoliza().getPrima()).isEqualByComparingTo(nuevaPrima);
        
        // Verify
        verify(polizaRepository).existsById(numeroPoliza);
        verify(validadorPolizaService).validarParaModificacion(polizaValida);
        verify(calculadoraPrimaService).calcularPrima(any(Poliza.class));
        verify(polizaRepository).save(any(Poliza.class));
    }
    
    @Test
    @DisplayName("Debe lanzar excepción al modificar póliza inexistente")
    void debeLanzarExcepcionAlModificarPolizaInexistente() {
        // Given
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(false);
        
        // When & Then
        assertThatThrownBy(() -> polizaService.modificar(polizaValida))
                .isInstanceOf(PolizaService.PolizaNoEncontradaException.class)
                .hasMessageContaining("No existe una póliza");
        
        // Verify
        verify(polizaRepository).existsById(numeroPoliza);
        verify(validadorPolizaService, never()).validarParaModificacion(any());
        verify(calculadoraPrimaService, never()).calcularPrima(any());
        verify(polizaRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Debe eliminar póliza existente")
    void debeEliminarPolizaExistente() {
        // Given
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(true);
        doNothing().when(polizaRepository).delete(numeroPoliza);
        
        // When
        polizaService.eliminar(numeroPoliza);
        
        // Then
        verify(polizaRepository).existsById(numeroPoliza);
        verify(polizaRepository).delete(numeroPoliza);
    }
    
    @Test
    @DisplayName("Debe lanzar excepción al eliminar póliza inexistente")
    void debeLanzarExcepcionAlEliminarPolizaInexistente() {
        // Given
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(false);
        
        // When & Then
        assertThatThrownBy(() -> polizaService.eliminar(numeroPoliza))
                .isInstanceOf(PolizaService.PolizaNoEncontradaException.class)
                .hasMessageContaining("No existe una póliza");
        
        // Verify
        verify(polizaRepository).existsById(numeroPoliza);
        verify(polizaRepository, never()).delete(any());
    }
    
    @Test
    @DisplayName("Debe validar antes de crear")
    void debeValidarAntesDeCrear() {
        // Given
        doThrow(new RuntimeException("Validación falló"))
                .when(validadorPolizaService).validarParaCreacion(polizaValida);
        
        // When & Then
        assertThatThrownBy(() -> polizaService.crear(polizaValida))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Validación falló");
        
        // Verify que no se ejecutaron pasos posteriores
        verify(validadorPolizaService).validarParaCreacion(polizaValida);
        verify(polizaRepository, never()).existsById(any());
        verify(calculadoraPrimaService, never()).calcularPrima(any());
        verify(polizaRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Debe calcular prima al crear")
    void debeCalcularPrimaAlCrear() {
        // Given
        BigDecimal primaEsperada = new BigDecimal("2500.00");
        
        when(polizaRepository.existsById(numeroPoliza)).thenReturn(false);
        when(calculadoraPrimaService.calcularPrima(any(Poliza.class))).thenReturn(primaEsperada);
        when(polizaRepository.save(any(Poliza.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        Poliza resultado = polizaService.crear(polizaValida);
        
        // Then
        assertThat(resultado.getDatosPoliza().getPrima()).isEqualByComparingTo(primaEsperada);
        verify(calculadoraPrimaService).calcularPrima(any(Poliza.class));
    }
}

// Made with Bob
