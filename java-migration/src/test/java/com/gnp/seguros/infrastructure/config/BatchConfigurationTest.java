package com.gnp.seguros.infrastructure.config;

import com.gnp.seguros.application.port.out.PolizaRepository;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Test de integración para Spring Batch
 * Verifica la migración de REPRPOL.jcl
 */
@SpringBootTest
@SpringBatchTest
class BatchConfigurationTest {
    
    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private Job reportePolizasJob;
    
    @MockBean
    private PolizaRepository polizaRepository;
    
    @TempDir
    Path tempDir;
    
    private List<Poliza> polizasMock;
    
    @BeforeEach
    void setUp() {
        // Crear datos de prueba
        polizasMock = List.of(
                crearPoliza("POL0000001", TipoPoliza.VIDA, EstadoPoliza.ACTIVA, 
                           new BigDecimal("1500.00"), new BigDecimal("500000.00")),
                crearPoliza("POL0000002", TipoPoliza.AUTO, EstadoPoliza.VENCIDA,
                           new BigDecimal("2500.00"), new BigDecimal("300000.00")),
                crearPoliza("POL0000003", TipoPoliza.GASTOS_MEDICOS, EstadoPoliza.ACTIVA,
                           new BigDecimal("3500.00"), new BigDecimal("1000000.00"))
        );
        
        // Configurar mocks
        when(polizaRepository.findAll()).thenReturn(polizasMock);
        when(polizaRepository.count()).thenReturn(3L);
        when(polizaRepository.countByEstado(EstadoPoliza.ACTIVA)).thenReturn(2L);
        when(polizaRepository.countByEstado(EstadoPoliza.VENCIDA)).thenReturn(1L);
        when(polizaRepository.countByEstado(EstadoPoliza.CANCELADA)).thenReturn(0L);
    }
    
    @Test
    void debeEjecutarJobReportePolizasExitosamente() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("timestamp", String.valueOf(System.currentTimeMillis()))
                .toJobParameters();
        
        // When
        JobExecution jobExecution = jobLauncher.run(reportePolizasJob, jobParameters);
        
        // Then
        assertThat(jobExecution.getStatus().isUnsuccessful()).isFalse();
        assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");
    }
    
    @Test
    void debeProcesarTodasLasPolizas() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("timestamp", String.valueOf(System.currentTimeMillis()))
                .toJobParameters();
        
        // When
        JobExecution jobExecution = jobLauncher.run(reportePolizasJob, jobParameters);
        
        // Then
        assertThat(jobExecution.getStepExecutions()).hasSize(1);
        var stepExecution = jobExecution.getStepExecutions().iterator().next();
        assertThat(stepExecution.getReadCount()).isEqualTo(3);
        assertThat(stepExecution.getWriteCount()).isEqualTo(3);
    }
    
    private Poliza crearPoliza(String numero, TipoPoliza tipo, EstadoPoliza estado,
                               BigDecimal prima, BigDecimal suma) {
        return Poliza.builder()
                .numeroPoliza(new NumeroPoliza(numero))
                .tipoPoliza(tipo)
                .asegurado(new Asegurado(
                        "Juan Pérez López",
                        LocalDate.of(1980, 5, 15),
                        new RFC("PELJ800515HDF"),
                        Sexo.MASCULINO
                ))
                .datosPoliza(new DatosPoliza(
                        LocalDate.of(2024, 1, 1),
                        LocalDate.of(2025, 1, 1),
                        prima,
                        suma,
                        estado
                ))
                .beneficiario(new Beneficiario(
                        "María Pérez",
                        "Esposa",
                        new BigDecimal("100.00")
                ))
                .build();
    }
}

// Made with Bob
