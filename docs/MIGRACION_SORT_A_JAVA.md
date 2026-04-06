# Migración de SORTMOZ.jcl a Java 21 + Spring Boot

## 📋 Análisis del JCL Original

El JCL [`SORTMOZ.jcl`](../jcl/SORTMOZ.jcl) utiliza:
- **DFSORT**: Utilería propietaria de IBM para ordenamiento
- **Entrada**: Archivo VSAM (PROD.POLIZAS.VSAM)
- **Salida**: Archivo de texto (PROD.MOZART.TXT)
- **Operación**: Ordenar por posiciones 5-10 (6 bytes)

---

## 🎯 Estrategia de Migración Recomendada

### Opción 1: Spring Batch (RECOMENDADA) ⭐

**Ventajas:**
- ✅ Diseñado específicamente para procesamiento batch
- ✅ Manejo de grandes volúmenes de datos
- ✅ Transaccionalidad y recuperación ante fallos
- ✅ Monitoreo y métricas integradas
- ✅ Escalabilidad (chunk-based processing)

**Arquitectura:**
```
┌─────────────────────────────────────────────────────────┐
│              Spring Batch Job: SortMozartJob            │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  Step 1: ReadSortWriteStep                             │
│  ┌────────────┐   ┌────────────┐   ┌────────────┐    │
│  │   Reader   │──►│ Processor  │──►│   Writer   │    │
│  │  (VSAM)    │   │  (Sort)    │   │ (Mozart)   │    │
│  └────────────┘   └────────────┘   └────────────┘    │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

### Opción 2: Spring Boot + Streams API

**Ventajas:**
- ✅ Código más simple y directo
- ✅ Uso de Java Streams para ordenamiento
- ✅ Menor overhead que Spring Batch
- ✅ Ideal para volúmenes medianos

**Desventajas:**
- ❌ Menos robusto para grandes volúmenes
- ❌ Sin recuperación automática ante fallos

### Opción 3: Apache Camel + Spring Boot

**Ventajas:**
- ✅ Excelente para integraciones
- ✅ Patrones EIP (Enterprise Integration Patterns)
- ✅ Conectores para múltiples fuentes de datos

---

## 💻 Implementación Recomendada: Spring Batch

### 1. Estructura del Proyecto

```
sort-mozart-service/
├── src/main/java/com/gnp/batch/
│   ├── SortMozartApplication.java
│   ├── config/
│   │   ├── BatchConfiguration.java
│   │   └── DataSourceConfiguration.java
│   ├── model/
│   │   └── PolizaRecord.java
│   ├── reader/
│   │   └── VsamFileItemReader.java
│   ├── processor/
│   │   └── SortingItemProcessor.java
│   ├── writer/
│   │   └── MozartFileItemWriter.java
│   └── listener/
│       └── JobCompletionListener.java
├── src/main/resources/
│   ├── application.yml
│   └── schema-h2.sql
└── pom.xml
```

### 2. Dependencias Maven (pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
    </parent>
    
    <groupId>com.gnp</groupId>
    <artifactId>sort-mozart-service</artifactId>
    <version>1.0.0</version>
    <name>Sort Mozart Service</name>
    
    <properties>
        <java.version>21</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Batch -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-batch</artifactId>
        </dependency>
        
        <!-- Database para metadata de Spring Batch -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Para lectura de archivos de longitud fija -->
        <dependency>
            <groupId>org.springframework.batch</groupId>
            <artifactId>spring-batch-infrastructure</artifactId>
        </dependency>
        
        <!-- Lombok para reducir boilerplate -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.batch</groupId>
            <artifactId>spring-batch-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### 3. Modelo de Datos (PolizaRecord.java)

```java
package com.gnp.batch.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa un registro de póliza del archivo VSAM
 * Tamaño total: 350 bytes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolizaRecord implements Comparable<PolizaRecord> {
    
    // Posiciones 1-4: Prefijo (4 bytes)
    private String prefix;
    
    // Posiciones 5-10: Campo de ordenamiento (6 bytes)
    private String sortKey;
    
    // Posiciones 11-350: Resto del registro (340 bytes)
    private String remainingData;
    
    // Línea completa original
    private String fullLine;
    
    /**
     * Comparación basada en el sortKey (posiciones 5-10)
     */
    @Override
    public int compareTo(PolizaRecord other) {
        return this.sortKey.compareTo(other.sortKey);
    }
    
    /**
     * Parse de línea de longitud fija
     */
    public static PolizaRecord fromFixedLengthLine(String line) {
        if (line == null || line.length() < 10) {
            throw new IllegalArgumentException("Línea inválida: " + line);
        }
        
        return PolizaRecord.builder()
            .prefix(line.substring(0, 4))
            .sortKey(line.substring(4, 10))  // Posiciones 5-10 (0-indexed: 4-10)
            .remainingData(line.length() > 10 ? line.substring(10) : "")
            .fullLine(line)
            .build();
    }
    
    /**
     * Convierte de vuelta a formato de línea fija
     */
    public String toFixedLengthLine() {
        return fullLine;
    }
}
```

### 4. Configuración de Spring Batch (BatchConfiguration.java)

```java
package com.gnp.batch.config;

import com.gnp.batch.listener.JobCompletionListener;
import com.gnp.batch.model.PolizaRecord;
import com.gnp.batch.processor.SortingItemProcessor;
import com.gnp.batch.reader.VsamFileItemReader;
import com.gnp.batch.writer.MozartFileItemWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configuración de Spring Batch para el job de ordenamiento
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class BatchConfiguration {
    
    @Value("${input.file.path:input/polizas.dat}")
    private String inputFilePath;
    
    @Value("${output.file.path:output/MOZART.txt}")
    private String outputFilePath;
    
    @Value("${batch.chunk.size:1000}")
    private int chunkSize;
    
    /**
     * Reader: Lee archivo de entrada (equivalente a SORTIN)
     */
    @Bean
    public ItemReader<PolizaRecord> reader() {
        return new VsamFileItemReader(inputFilePath);
    }
    
    /**
     * Processor: Procesa y ordena los registros
     */
    @Bean
    public ItemProcessor<PolizaRecord, PolizaRecord> processor() {
        return new SortingItemProcessor();
    }
    
    /**
     * Writer: Escribe archivo de salida (equivalente a SORTOUT)
     */
    @Bean
    public ItemWriter<PolizaRecord> writer() {
        return new MozartFileItemWriter(outputFilePath);
    }
    
    /**
     * Step: Define el paso de lectura-procesamiento-escritura
     */
    @Bean
    public Step sortStep(JobRepository jobRepository,
                         PlatformTransactionManager transactionManager,
                         ItemReader<PolizaRecord> reader,
                         ItemProcessor<PolizaRecord, PolizaRecord> processor,
                         ItemWriter<PolizaRecord> writer) {
        
        return new StepBuilder("sortStep", jobRepository)
            .<PolizaRecord, PolizaRecord>chunk(chunkSize, transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }
    
    /**
     * Job: Define el job completo (equivalente a SORTMOZ.jcl)
     */
    @Bean
    public Job sortMozartJob(JobRepository jobRepository,
                             Step sortStep,
                             JobCompletionListener listener) {
        
        return new JobBuilder("sortMozartJob", jobRepository)
            .listener(listener)
            .start(sortStep)
            .build();
    }
}
```

### 5. Reader Personalizado (VsamFileItemReader.java)

```java
package com.gnp.batch.reader;

import com.gnp.batch.model.PolizaRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.core.io.FileSystemResource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reader que lee el archivo de entrada y lo ordena en memoria
 * Equivalente a SORTIN + DFSORT
 */
@Slf4j
public class VsamFileItemReader implements ItemReader<PolizaRecord> {
    
    private final String inputFilePath;
    private List<PolizaRecord> sortedRecords;
    private int currentIndex = 0;
    private boolean initialized = false;
    
    public VsamFileItemReader(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }
    
    @Override
    public PolizaRecord read() throws Exception {
        // Inicializar y ordenar en la primera lectura
        if (!initialized) {
            initialize();
        }
        
        // Retornar siguiente registro ordenado
        if (currentIndex < sortedRecords.size()) {
            return sortedRecords.get(currentIndex++);
        }
        
        return null; // Fin del archivo
    }
    
    /**
     * Lee todo el archivo y lo ordena en memoria
     * Equivalente a DFSORT FIELDS=(5,6,CH,A)
     */
    private void initialize() throws Exception {
        log.info("Leyendo y ordenando archivo: {}", inputFilePath);
        
        FlatFileItemReader<String> fileReader = new FlatFileItemReader<>();
        fileReader.setResource(new FileSystemResource(inputFilePath));
        fileReader.setLineMapper(new LineMapper<String>() {
            @Override
            public String mapLine(String line, int lineNumber) {
                return line;
            }
        });
        fileReader.open(new org.springframework.batch.item.ExecutionContext());
        
        // Leer todos los registros
        List<PolizaRecord> records = new ArrayList<>();
        String line;
        while ((line = fileReader.read()) != null) {
            try {
                records.add(PolizaRecord.fromFixedLengthLine(line));
            } catch (Exception e) {
                log.error("Error parseando línea: {}", line, e);
            }
        }
        fileReader.close();
        
        // Ordenar por sortKey (posiciones 5-10)
        // Equivalente a SORT FIELDS=(5,6,CH,A) OPTION EQUALS
        Collections.sort(records);
        
        this.sortedRecords = records;
        this.initialized = true;
        
        log.info("Archivo ordenado. Total registros: {}", records.size());
    }
}
```

### 6. Processor (SortingItemProcessor.java)

```java
package com.gnp.batch.processor;

import com.gnp.batch.model.PolizaRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

/**
 * Processor que puede aplicar transformaciones adicionales
 * En este caso, solo pasa los registros ya ordenados
 */
@Slf4j
public class SortingItemProcessor implements ItemProcessor<PolizaRecord, PolizaRecord> {
    
    @Override
    public PolizaRecord process(PolizaRecord item) throws Exception {
        // Aquí se pueden aplicar transformaciones adicionales
        // Por ahora, solo pasamos el registro
        return item;
    }
}
```

### 7. Writer (MozartFileItemWriter.java)

```java
package com.gnp.batch.writer;

import com.gnp.batch.model.PolizaRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Writer que escribe los registros ordenados al archivo de salida
 * Equivalente a SORTOUT (MOZART.txt)
 */
@Slf4j
public class MozartFileItemWriter implements ItemWriter<PolizaRecord> {
    
    private final String outputFilePath;
    private BufferedWriter writer;
    private boolean initialized = false;
    
    public MozartFileItemWriter(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }
    
    @Override
    public void write(Chunk<? extends PolizaRecord> chunk) throws Exception {
        if (!initialized) {
            initialize();
        }
        
        for (PolizaRecord record : chunk) {
            writer.write(record.toFixedLengthLine());
            writer.newLine();
        }
        writer.flush();
    }
    
    private void initialize() throws IOException {
        log.info("Inicializando writer para archivo: {}", outputFilePath);
        
        // Crear directorios si no existen
        Files.createDirectories(Paths.get(outputFilePath).getParent());
        
        // Abrir archivo para escritura
        this.writer = new BufferedWriter(new FileWriter(outputFilePath));
        this.initialized = true;
    }
    
    /**
     * Cerrar el writer al finalizar
     */
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
            log.info("Archivo de salida cerrado: {}", outputFilePath);
        }
    }
}
```

### 8. Listener (JobCompletionListener.java)

```java
package com.gnp.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

/**
 * Listener para monitorear la ejecución del job
 */
@Slf4j
@Component
public class JobCompletionListener implements JobExecutionListener {
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("=== Iniciando Job: {} ===", jobExecution.getJobInstance().getJobName());
        log.info("Job ID: {}", jobExecution.getJobId());
        log.info("Hora inicio: {}", jobExecution.getStartTime());
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            log.info("=== Job completado exitosamente ===");
            log.info("Registros leídos: {}", jobExecution.getStepExecutions()
                .stream()
                .mapToLong(se -> se.getReadCount())
                .sum());
            log.info("Registros escritos: {}", jobExecution.getStepExecutions()
                .stream()
                .mapToLong(se -> se.getWriteCount())
                .sum());
            log.info("Duración: {} ms", jobExecution.getEndTime().getTime() - 
                jobExecution.getStartTime().getTime());
        } else if (jobExecution.getStatus() == BatchStatus.FAILED) {
            log.error("=== Job falló ===");
            jobExecution.getAllFailureExceptions().forEach(ex -> 
                log.error("Error: ", ex));
        }
    }
}
```

### 9. Aplicación Principal (SortMozartApplication.java)

```java
package com.gnp.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;

/**
 * Aplicación Spring Boot para ordenamiento de archivos
 * Migración de SORTMOZ.jcl a Java 21 + Spring Batch
 */
@SpringBootApplication
@EnableBatchProcessing
public class SortMozartApplication {
    
    public static void main(String[] args) {
        System.exit(SpringApplication.exit(
            SpringApplication.run(SortMozartApplication.class, args)
        ));
    }
}
```

### 10. Configuración (application.yml)

```yaml
spring:
  application:
    name: sort-mozart-service
  
  batch:
    job:
      enabled: true
    jdbc:
      initialize-schema: always
  
  datasource:
    url: jdbc:h2:mem:batchdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

# Configuración del batch
input:
  file:
    path: ${INPUT_FILE:input/polizas.dat}

output:
  file:
    path: ${OUTPUT_FILE:output/MOZART.txt}

batch:
  chunk:
    size: ${CHUNK_SIZE:1000}

# Logging
logging:
  level:
    com.gnp.batch: DEBUG
    org.springframework.batch: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

---

## 🚀 Ejecución

### Opción 1: Línea de comandos
```bash
java -jar sort-mozart-service-1.0.0.jar \
  --input.file.path=/path/to/input/polizas.dat \
  --output.file.path=/path/to/output/MOZART.txt
```

### Opción 2: Docker
```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/sort-mozart-service-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Opción 3: Kubernetes CronJob
```yaml
apiVersion: batch/v1
kind: CronJob
metadata:
  name: sort-mozart-job
spec:
  schedule: "0 23 * * *"  # Diario a las 23:00
  jobTemplate:
    spec:
      template:
        spec:
          containers:
          - name: sort-mozart
            image: gnp/sort-mozart-service:1.0.0
            env:
            - name: INPUT_FILE
              value: "/data/input/polizas.dat"
            - name: OUTPUT_FILE
              value: "/data/output/MOZART.txt"
          restartPolicy: OnFailure
```

---

## 📊 Comparación: JCL vs Java

| Aspecto | JCL + DFSORT | Java 21 + Spring Batch |
|---------|--------------|------------------------|
| **Performance** | ⚡ Muy rápido (optimizado mainframe) | 🚀 Rápido (depende de hardware) |
| **Escalabilidad** | ❌ Limitada al mainframe | ✅ Horizontal (cloud-native) |
| **Mantenibilidad** | ❌ Difícil (sintaxis antigua) | ✅ Fácil (código moderno) |
| **Testing** | ❌ Complejo | ✅ Unit tests, integration tests |
| **Monitoreo** | ⚠️ Básico (SYSOUT) | ✅ Métricas, logs, dashboards |
| **Costo** | 💰 Alto (MIPS mainframe) | 💵 Menor (cloud/on-premise) |
| **Portabilidad** | ❌ Solo mainframe | ✅ Multiplataforma |
| **CI/CD** | ❌ Difícil integración | ✅ Nativo |

---

## 🎯 Recomendaciones Finales

### Para Migración Completa:
1. **Usar Spring Batch** para mantener robustez y escalabilidad
2. **Implementar tests exhaustivos** comparando salidas JCL vs Java
3. **Ejecutar en paralelo** durante período de transición
4. **Monitorear performance** y ajustar chunk size
5. **Considerar particionamiento** para archivos muy grandes

### Para Optimización:
```java
// Para archivos muy grandes, usar particionamiento
@Bean
public Step partitionedStep(JobRepository jobRepository,
                            Step sortStep,
                            Partitioner partitioner) {
    return new StepBuilder("partitionedStep", jobRepository)
        .partitioner("sortStep", partitioner)
        .step(sortStep)
        .gridSize(4) // 4 particiones paralelas
        .build();
}
```

### Para Integración con Mainframe:
- Usar **IBM MQ** para comunicación
- Implementar **FTP/SFTP** para transferencia de archivos
- Considerar **IBM Connect:Direct** para archivos grandes

---

**¿Necesitas ayuda con alguna parte específica de la implementación?** 🚀