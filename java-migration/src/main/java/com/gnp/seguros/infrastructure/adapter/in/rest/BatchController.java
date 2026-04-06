package com.gnp.seguros.infrastructure.adapter.in.rest;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controlador REST para ejecutar jobs batch
 * Permite ejecutar el reporte de pólizas desde una API REST
 */
@RestController
@RequestMapping("/api/batch")
public class BatchController {
    
    private final JobLauncher jobLauncher;
    private final Job reportePolizasJob;
    
    public BatchController(JobLauncher jobLauncher, Job reportePolizasJob) {
        this.jobLauncher = jobLauncher;
        this.reportePolizasJob = reportePolizasJob;
    }
    
    /**
     * Ejecuta el job de reporte de pólizas
     * Equivalente a: //REPRPOL EXEC PGM=REPRPOL en JCL
     * 
     * @return Resultado de la ejecución
     */
    @PostMapping("/reporte-polizas")
    public ResponseEntity<Map<String, Object>> ejecutarReportePolizas() {
        try {
            // Crear parámetros únicos para cada ejecución
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("timestamp", LocalDateTime.now().toString())
                    .toJobParameters();
            
            // Ejecutar el job
            var execution = jobLauncher.run(reportePolizasJob, jobParameters);
            
            return ResponseEntity.ok(Map.of(
                    "status", execution.getStatus().toString(),
                    "exitStatus", execution.getExitStatus().getExitCode(),
                    "startTime", execution.getStartTime(),
                    "endTime", execution.getEndTime(),
                    "message", "Reporte generado exitosamente en output/MOZART.txt"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "status", "ERROR",
                            "message", e.getMessage()
                    ));
        }
    }
}

// Made with Bob
