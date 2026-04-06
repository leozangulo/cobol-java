# Guía del Desarrollador - Sistema de Pólizas GNP

## 👨‍💻 Introducción

Esta guía está diseñada para desarrolladores que necesitan mantener, modificar o entender el sistema legacy de gestión de pólizas de GNP.

## 🎯 Audiencia

- Desarrolladores COBOL
- Analistas de sistemas
- Arquitectos de modernización
- Personal de mantenimiento

## 📚 Prerequisitos

### Conocimientos Requeridos

- **COBOL**: Sintaxis básica, COBOL 85
- **CICS**: Comandos básicos, manejo de transacciones
- **DB2**: SQL embebido, cursores
- **VSAM**: Organización KSDS, acceso indexado
- **JCL**: Sintaxis básica, procedimientos
- **TSO/ISPF**: Navegación, edición

### Herramientas Necesarias

- Acceso a mainframe z/OS
- TSO/ISPF
- CICS Explorer (opcional)
- DB2 Admin Tool
- Editor de código (ISPF Edit o moderno con syntax highlighting)

## 🗂️ Estructura del Proyecto

```
DEMO GNP - Cobol/
├── src/cobol/              # Código fuente COBOL
│   ├── POLMAIN.cbl         # Programa principal CICS
│   ├── CALCPRIM.cbl        # Cálculo de primas
│   ├── VALIDPOL.cbl        # Validación de datos
│   └── REPRPOL.cbl         # Reporte batch
├── copybooks/              # Estructuras de datos compartidas
│   ├── POLIZA.cpy          # Estructura de póliza (350 bytes)
│   ├── CLIENTE.cpy         # Estructura de cliente
│   ├── ERRORES.cpy         # Códigos de error
│   └── WORKAREA.cpy        # Variables globales
├── jcl/                    # Jobs JCL
│   ├── COMPILE.jcl         # Compilación de programas
│   └── REPRPOL.jcl         # Ejecución de reporte
├── cics/                   # Definiciones CICS
│   └── CICS-DEFINITIONS.txt
├── db2/                    # Scripts DB2
│   └── DB2-DDL.sql
├── vsam/                   # Definiciones VSAM
│   └── VSAM-DEFINITIONS.txt
└── docs/                   # Documentación
    ├── ARQUITECTURA_TECNICA.md
    └── GUIA_DESARROLLADOR.md
```

## 🔧 Configuración del Entorno de Desarrollo

### 1. Acceso al Mainframe

```bash
# Conectar vía TSO
TSO LOGON USERID(DEVUSER)

# Navegar a ISPF
ISPF
```

### 2. Configurar Librerías

```jcl
// Agregar a tu LOGON PROC
//SYSEXEC  DD DSN=PROD.COBOL.CLIST,DISP=SHR
//SYSPROC  DD DSN=PROD.COBOL.REXX,DISP=SHR
//ISPPLIB  DD DSN=PROD.COBOL.PANELS,DISP=SHR
//ISPMLIB  DD DSN=PROD.COBOL.MSGS,DISP=SHR
//ISPSLIB  DD DSN=PROD.COBOL.SKELS,DISP=SHR
```

### 3. Variables de Entorno

```
CICS Region: CICSPROD
DB2 Subsystem: DB2P
VSAM Catalog: USERCAT.PROD
```

## 📝 Convenciones de Código

### Nomenclatura

#### Variables COBOL
```cobol
WS-*        Working Storage (variables locales)
LS-*        Linkage Section (parámetros)
POL-*       Póliza (estructura de datos)
CLI-*       Cliente
WS-TAB-*    Tablas
WS-SW-*     Switches/Flags
WS-COD-*    Códigos
```

#### Programas
```
POLMAIN     Programa principal (6-8 caracteres)
CALCPRIM    Cálculo de primas
VALIDPOL    Validación
REPRPOL     Reporte
```

#### Copybooks
```
POLIZA.cpy  Estructura de póliza
CLIENTE.cpy Estructura de cliente
ERRORES.cpy Códigos de error
```

### Estilo de Código

```cobol
       * Comentarios con asterisco en columna 7
       * Usar mayúsculas para palabras reservadas
       * Indentar 4 espacios por nivel
       
       IDENTIFICATION DIVISION.
       PROGRAM-ID. EJEMPLO.
       
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  WS-VARIABLES.
           05  WS-CONTADOR          PIC 9(05) VALUE ZERO.
           05  WS-TOTAL             PIC 9(11)V99 VALUE ZERO.
           
       PROCEDURE DIVISION.
       MAIN-PROCESS.
           PERFORM INICIALIZAR
           PERFORM PROCESAR-DATOS
           PERFORM FINALIZAR
           GOBACK.
```

## 🔨 Tareas Comunes de Desarrollo

### 1. Compilar un Programa

#### Opción A: Usando JCL
```jcl
//COMPILE  JOB (ACCT),'COMPILAR',CLASS=A
//STEP1    EXEC PROC=COBUCL
//COB.SYSIN DD DSN=PROD.COBOL.SOURCE(POLMAIN),DISP=SHR
//COB.SYSLIB DD DSN=PROD.COBOL.COPYLIB,DISP=SHR
//LKED.SYSLMOD DD DSN=PROD.COBOL.LOADLIB(POLMAIN),DISP=SHR
```

#### Opción B: Usando ISPF (Opción 3.4)
1. Editar programa: `E PROD.COBOL.SOURCE(POLMAIN)`
2. Comando: `SUBMIT COMPILE.jcl`
3. Verificar output: `ST` (Status)

### 2. Agregar un Nuevo Campo a la Póliza

#### Paso 1: Modificar Copybook
```cobol
       * POLIZA.cpy
       01  POL-RECORD.
           05  POL-NUM              PIC 9(10).
           05  POL-TIPO             PIC X(02).
           ...
           05  POL-NUEVO-CAMPO      PIC X(20).  * NUEVO
           05  POL-FILLER           PIC X(30).  * AJUSTAR FILLER
```

#### Paso 2: Actualizar VSAM
```
* Redefinir cluster con nuevo tamaño
DELETE PROD.POLIZAS.VSAM CLUSTER
DEFINE CLUSTER (NAME(PROD.POLIZAS.VSAM) ... RECORDSIZE(370 370))
```

#### Paso 3: Actualizar DB2
```sql
ALTER TABLE POLIZAS.POLIZAS
ADD COLUMN POL_NUEVO_CAMPO VARCHAR(20);
```

#### Paso 4: Recompilar Programas
```bash
Submit COMPILE.jcl
```

### 3. Agregar Nueva Validación

```cobol
       * En VALIDPOL.cbl
       VALIDAR-NUEVO-CAMPO.
           IF POL-NUEVO-CAMPO = SPACES
               MOVE 'E010' TO LS-ERROR-CODE
               GO TO VALIDAR-NUEVO-CAMPO-FIN
           END-IF
           
           * Validación específica
           IF POL-NUEVO-CAMPO NOT NUMERIC
               MOVE 'E011' TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-NUEVO-CAMPO-FIN.
           EXIT.
```

### 4. Modificar Cálculo de Prima

```cobol
       * En CALCPRIM.cbl
       CALCULAR-PRIMA-BASE.
           COMPUTE WS-PRIMA-BASE = 
               (POL-SUMA-ASEG * 0.001) *
               WS-FACTOR-EDAD *
               WS-FACTOR-TIPO *
               WS-FACTOR-SEXO *
               WS-NUEVO-FACTOR.  * AGREGAR NUEVO FACTOR
```

### 5. Agregar Nuevo Código de Error

```cobol
       * En ERRORES.cpy
       01  WS-ERROR-CODES.
           05  ERR-OK               PIC X(04) VALUE '0000'.
           ...
           05  ERR-NUEVO-ERROR      PIC X(04) VALUE 'E010'.
```

## 🐛 Debugging

### Técnicas de Debug en CICS

#### 1. CEDF (CICS Execution Diagnostic Facility)
```
CEDF ON          Activar debug
CEDF OFF         Desactivar debug
```

#### 2. Displays en Código
```cobol
       DISPLAY 'DEBUG: WS-CONTADOR = ' WS-CONTADOR
       DISPLAY 'DEBUG: POL-NUM = ' POL-NUM
```

#### 3. Temporary Storage Queue
```cobol
       EXEC CICS WRITEQ TS
           QUEUE('DEBUG')
           FROM(WS-DEBUG-DATA)
           LENGTH(100)
       END-EXEC
```

### Análisis de ABENDs

#### Códigos Comunes
```
ASRA    - Program check (división por cero, etc.)
AICA    - Runaway task (loop infinito)
AEY9    - SQL error
AEIV    - Invalid request
```

#### Analizar Dump
```
1. Obtener transaction dump
2. Buscar PSW (Program Status Word)
3. Identificar offset del error
4. Correlacionar con listing de compilación
```

## 🧪 Testing

### Pruebas Unitarias (Manual)

#### Test Case: Crear Póliza
```
Entrada:
  LS-OPERACION = '02'
  LS-POLIZA-NUM = 1234567890
  POL-TIPO = '01'
  POL-ASEG-NOM = 'JUAN PEREZ'
  POL-SUMA-ASEG = 100000.00

Resultado Esperado:
  LS-RETURN-CODE = '0000'
  POL-PRIMA calculada correctamente
  Registro en VSAM
  Registro en DB2
```

#### Test Case: Validación de Fecha Inválida
```
Entrada:
  POL-FEC-INI = 20241301  (mes inválido)

Resultado Esperado:
  LS-RETURN-CODE = 'E003'
```

### Pruebas de Integración

```cobol
* Script de prueba
1. Crear póliza (operación 02)
2. Consultar póliza (operación 01)
3. Modificar póliza (operación 03)
4. Consultar nuevamente
5. Eliminar póliza (operación 04)
6. Verificar eliminación
```

### Pruebas de Carga (Batch)

```jcl
//TESTLOAD JOB ...
//STEP1    EXEC PGM=REPRPOL
//POLVSAM  DD DSN=TEST.POLIZAS.VSAM,DISP=SHR
//REPROUT  DD DSN=TEST.REPORTES.OUTPUT,DISP=(NEW,CATLG)
```

## 📊 Monitoreo y Performance

### Comandos CICS Útiles

```
CEMT I TRAN(POL1)        Ver estado de transacción
CEMT I PROG(POLMAIN)     Ver estado de programa
CEMT I FILE(POLVSAM)     Ver estado de archivo
CEMT S PROG(POLMAIN) NEW Refrescar programa
```

### Queries DB2 de Monitoreo

```sql
-- Verificar pólizas creadas hoy
SELECT COUNT(*) 
FROM POLIZAS.POLIZAS
WHERE DATE(FEC_ALTA) = CURRENT DATE;

-- Pólizas por estado
SELECT POL_ESTADO, COUNT(*), SUM(POL_PRIMA)
FROM POLIZAS.POLIZAS
GROUP BY POL_ESTADO;

-- Top 10 agentes
SELECT POL_AGENTE, COUNT(*) AS TOTAL_POLIZAS
FROM POLIZAS.POLIZAS
GROUP BY POL_AGENTE
ORDER BY TOTAL_POLIZAS DESC
FETCH FIRST 10 ROWS ONLY;
```

### Estadísticas VSAM

```
LISTCAT ENTRIES(PROD.POLIZAS.VSAM) ALL
```

## 🔄 Proceso de Deployment

### 1. Desarrollo
```
1. Modificar código en TEST.COBOL.SOURCE
2. Compilar en TEST.COBOL.LOADLIB
3. Probar en CICS región TEST
```

### 2. QA
```
1. Copiar a QA.COBOL.SOURCE
2. Compilar en QA.COBOL.LOADLIB
3. Ejecutar suite de pruebas
4. Obtener aprobación
```

### 3. Producción
```
1. Backup de PROD.COBOL.LOADLIB
2. Copiar load modules a PROD
3. CEMT S PROG(POLMAIN) NEW
4. Verificar funcionamiento
5. Monitorear por 24 horas
```

## 🚨 Troubleshooting

### Problema: Programa no se actualiza en CICS

**Solución**:
```
CEMT S PROG(POLMAIN) NEW
```

### Problema: Error VSAM E200

**Causa**: Archivo VSAM no disponible

**Solución**:
```
1. Verificar que el archivo existe
2. Verificar permisos RACF
3. Verificar que no esté en uso exclusivo
```

### Problema: SQLCODE -811

**Causa**: SELECT retorna más de una fila

**Solución**:
```cobol
* Usar cursor o agregar FETCH FIRST 1 ROW ONLY
EXEC SQL
    SELECT POL_NUM INTO :POL-NUM
    FROM POLIZAS.POLIZAS
    WHERE POL_ASEG_RFC = :POL-ASEG-RFC
    FETCH FIRST 1 ROW ONLY
END-EXEC
```

### Problema: Loop Infinito (AICA)

**Prevención**:
```cobol
* Siempre usar contador de seguridad
01  WS-LOOP-COUNTER    PIC 9(05) VALUE ZERO.

PERFORM UNTIL WS-EOF OR WS-LOOP-COUNTER > 10000
    ADD 1 TO WS-LOOP-COUNTER
    * ... proceso ...
END-PERFORM
```

## 📖 Recursos Adicionales

### Documentación IBM

- [COBOL Language Reference](https://www.ibm.com/docs/en/cobol-zos)
- [CICS Transaction Server](https://www.ibm.com/docs/en/cics-ts)
- [DB2 for z/OS](https://www.ibm.com/docs/en/db2-for-zos)
- [VSAM Administration](https://www.ibm.com/docs/en/zos)

### Comandos de Referencia Rápida

```
TSO Commands:
  EDIT      Editar dataset
  SUBMIT    Enviar JCL
  STATUS    Ver status de job
  OUTPUT    Ver output de job
  DELETE    Eliminar dataset

ISPF Options:
  0   Settings
  1   View
  2   Edit
  3   Utilities
  4   Foreground
  5   Batch
  6   Command

CICS Commands:
  CEMT I    Inquire
  CEMT S    Set
  CEDF      Debug
  CECI      Command interpreter
```

## 🎓 Mejores Prácticas

### 1. Siempre Usar Copybooks
```cobol
* MAL - Duplicar estructura
01  POL-RECORD.
    05  POL-NUM    PIC 9(10).
    ...

* BIEN - Usar copybook
COPY POLIZA.
```

### 2. Manejo de Errores Consistente
```cobol
* Siempre verificar file status
READ POLIZA-FILE
    INVALID KEY
        MOVE ERR-POL-NOEXIST TO LS-RETURN-CODE
        PERFORM LOG-ERROR
        GO TO PROCESO-FIN
END-READ
```

### 3. Documentar Cambios
```cobol
       * MODIFICACION: 2024-03-26 - Juan Perez
       * DESCRIPCION: Agregar validación de RFC
       * TICKET: INC-12345
```

### 4. Evitar GO TO Cuando Sea Posible
```cobol
* MAL
IF ERROR
    GO TO ERROR-ROUTINE
END-IF

* BIEN
IF ERROR
    PERFORM ERROR-ROUTINE
END-IF
```

### 5. Usar Nombres Descriptivos
```cobol
* MAL
01  WS-X    PIC 9(05).

* BIEN
01  WS-CONTADOR-POLIZAS    PIC 9(05).
```

## 🔐 Seguridad

### Consideraciones

1. **Nunca** hardcodear passwords
2. **Siempre** validar entrada de usuario
3. **Usar** RACF para control de acceso
4. **Auditar** cambios críticos
5. **Encriptar** datos sensibles (en modernización)

### Ejemplo de Validación
```cobol
       VALIDAR-RFC.
           * Verificar longitud
           IF FUNCTION LENGTH(POL-ASEG-RFC) NOT = 13
               MOVE ERR-CLI-NOEXIST TO LS-ERROR-CODE
               GO TO VALIDAR-RFC-FIN
           END-IF
           
           * Verificar formato básico
           IF POL-ASEG-RFC(1:4) NOT ALPHABETIC
               MOVE ERR-CLI-NOEXIST TO LS-ERROR-CODE
           END-IF.
```

## 📞 Soporte

### Contactos

- **Equipo COBOL**: cobol-team@gnp.com.mx
- **DBA DB2**: dba-db2@gnp.com.mx
- **CICS Support**: cics-support@gnp.com.mx
- **Mainframe Ops**: mainframe-ops@gnp.com.mx

### Proceso de Escalación

1. **Nivel 1**: Desarrollador local
2. **Nivel 2**: Líder técnico
3. **Nivel 3**: Arquitecto de sistemas
4. **Nivel 4**: IBM Support

---

**Documento**: Guía del Desarrollador v1.0  
**Última Actualización**: 2024  
**Mantenido por**: Equipo de Desarrollo COBOL  
**Próxima Revisión**: Trimestral