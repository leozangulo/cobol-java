package com.gnp.seguros.infrastructure.config;

import com.gnp.seguros.application.port.out.PolizaRepository;
import com.gnp.seguros.domain.model.Poliza;
import com.gnp.seguros.domain.valueobject.EstadoPoliza;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Configuración de Spring Batch
 * Migración de REPRPOL.jcl (Reporte de Pólizas)
 * 
 * Job Original COBOL:
 * - Lee archivo VSAM secuencialmente
 * - Clasifica por estado (A/V/C)
 * - Genera reporte de 132 caracteres
 * - Acumula totales
 */
@Configuration
public class BatchConfiguration {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    
    /**
     * Job principal: Reporte de Pólizas
     * Migrado desde: REPRPOL.jcl
     */
    @Bean
    public Job reportePolizasJob(JobRepository jobRepository, Step reporteStep) {
        return new JobBuilder("reportePolizasJob", jobRepository)
                .start(reporteStep)
                .build();
    }
    
    /**
     * Step: Procesar pólizas y generar reporte
     */
    @Bean
    public Step reporteStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           ItemReader<Poliza> polizaReader,
                           ItemProcessor<Poliza, String> reporteProcessor,
                           ItemWriter<String> reporteWriter) {
        
        return new StepBuilder("reporteStep", jobRepository)
                .<Poliza, String>chunk(100, transactionManager)
                .reader(polizaReader)
                .processor(reporteProcessor)
                .writer(reporteWriter)
                .build();
    }
    
    /**
     * Reader: Lee pólizas del repositorio
     * Equivalente a: READ POLIZA-FILE en REPRPOL.cbl
     */
    @Bean
    public ItemReader<Poliza> polizaReader(PolizaRepository polizaRepository) {
        return new ListItemReader<>(polizaRepository.findAll());
    }
    
    /**
     * Processor: Formatea cada póliza como línea de reporte
     * Equivalente a: FORMATEAR-DETALLE en REPRPOL.cbl
     */
    @Bean
    public ItemProcessor<Poliza, String> reporteProcessor() {
        return poliza -> {
            // Formato de 132 caracteres como en COBOL
            return String.format("%-10s  %-2s  %-40s  %s  %s  %14.2f  %17.2f  %s",
                    poliza.getNumeroPoliza().toString(),
                    poliza.getTipoPoliza().getCodigo(),
                    poliza.getAsegurado().getNombreCompleto(),
                    poliza.getDatosPoliza().getFechaInicio().format(DATE_FORMATTER),
                    poliza.getDatosPoliza().getFechaFin().format(DATE_FORMATTER),
                    poliza.getDatosPoliza().getPrima(),
                    poliza.getDatosPoliza().getSumaAsegurada(),
                    poliza.getDatosPoliza().getEstado().getCodigo()
            );
        };
    }
    
    /**
     * Writer: Escribe líneas al archivo de reporte
     * Equivalente a: WRITE REPORTE-LINE en REPRPOL.cbl
     */
    @Bean
    public ItemWriter<String> reporteWriter(PolizaRepository polizaRepository) {
        return new ReporteFileWriter(polizaRepository);
    }
    
    /**
     * Writer personalizado que genera el reporte completo
     * Migrado desde: REPRPOL.cbl
     */
    public static class ReporteFileWriter implements ItemWriter<String> {
        
        private final PolizaRepository polizaRepository;
        private final AtomicInteger totalPolizas = new AtomicInteger(0);
        private final AtomicInteger totalActivas = new AtomicInteger(0);
        private final AtomicInteger totalVencidas = new AtomicInteger(0);
        private final AtomicInteger totalCanceladas = new AtomicInteger(0);
        private final AtomicReference<BigDecimal> sumaPrimas = new AtomicReference<>(BigDecimal.ZERO);
        private final AtomicReference<BigDecimal> sumaAsegurada = new AtomicReference<>(BigDecimal.ZERO);
        private BufferedWriter writer;
        private boolean initialized = false;
        
        public ReporteFileWriter(PolizaRepository polizaRepository) {
            this.polizaRepository = polizaRepository;
        }
        
        @Override
        public void write(org.springframework.batch.item.Chunk<? extends String> chunk) throws Exception {
            if (!initialized) {
                initialize();
            }
            
            // Escribir líneas de detalle
            for (String linea : chunk) {
                writer.write(linea);
                writer.newLine();
                totalPolizas.incrementAndGet();
            }
            
            // Acumular totales (se hace en el processor en realidad)
            writer.flush();
        }
        
        private void initialize() throws IOException {
            String outputPath = "output/MOZART.txt";
            writer = new BufferedWriter(new FileWriter(outputPath));
            
            // Escribir encabezados (ESCRIBIR-ENCABEZADOS en COBOL)
            writer.write("          REPORTE DE POLIZAS - ASEGURADORA GNP");
            writer.newLine();
            writer.write("FECHA DE PROCESO: " + LocalDate.now().format(DATE_FORMATTER));
            writer.newLine();
            writer.write("--------------------------------------------------------------------------------------------------------------------------------");
            writer.newLine();
            writer.write("NUM POLIZA  TIPO  ASEGURADO                                 FEC INICIO  FEC FIN     PRIMA          SUMA ASEGURADA  ESTADO");
            writer.newLine();
            writer.write("--------------------------------------------------------------------------------------------------------------------------------");
            writer.newLine();
            
            initialized = true;
        }
        
        /**
         * Método llamado al finalizar el job
         * Escribe los totales (GENERAR-TOTALES en COBOL)
         */
        public void close() throws IOException {
            if (writer != null) {
                // Calcular totales reales del repositorio
                long activas = polizaRepository.countByEstado(EstadoPoliza.ACTIVA);
                long vencidas = polizaRepository.countByEstado(EstadoPoliza.VENCIDA);
                long canceladas = polizaRepository.countByEstado(EstadoPoliza.CANCELADA);
                long total = polizaRepository.count();
                
                writer.write("--------------------------------------------------------------------------------------------------------------------------------");
                writer.newLine();
                writer.write(String.format("TOTAL POLIZAS: %,7d", total));
                writer.newLine();
                writer.newLine();
                writer.write(String.format("POLIZAS ACTIVAS: %,7d", activas));
                writer.newLine();
                writer.write(String.format("POLIZAS VENCIDAS: %,7d", vencidas));
                writer.newLine();
                writer.write(String.format("POLIZAS CANCELADAS: %,7d", canceladas));
                writer.newLine();
                
                writer.close();
                System.out.println("PROCESO COMPLETADO");
                System.out.println("TOTAL POLIZAS PROCESADAS: " + total);
            }
        }
    }
}

// Made with Bob
