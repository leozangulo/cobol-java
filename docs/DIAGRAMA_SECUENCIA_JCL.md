# Diagrama de Secuencia - Cadena de Ejecución JCL
## Sistema de Gestión de Pólizas GNP

---

## 📋 Flujo de Compilación (COMPILE.jcl)

```mermaid
sequenceDiagram
    participant JCL as COMPILE.jcl
    participant COBUCL as Proc COBUCL
    participant POLMAIN as POLMAIN.cbl
    participant CALCPRIM as CALCPRIM.cbl
    participant VALIDPOL as VALIDPOL.cbl
    participant REPRPOL as REPRPOL.cbl
    participant LOADLIB as PROD.COBOL.LOADLIB
    
    Note over JCL: Inicio Job COMPILE
    
    rect rgb(200, 220, 240)
        Note over JCL,LOADLIB: STEP 1: Compilar POLMAIN
        JCL->>COBUCL: EXEC PROC=COBUCL
        COBUCL->>POLMAIN: Leer SOURCE(POLMAIN)
        POLMAIN-->>COBUCL: Código fuente
        COBUCL->>COBUCL: Compilar COBOL<br/>FLAGW,LOAD,SUPMAP
        COBUCL->>LOADLIB: Generar LOADLIB(POLMAIN)
        LOADLIB-->>JCL: ✓ POLMAIN compilado
    end
    
    rect rgb(220, 240, 200)
        Note over JCL,LOADLIB: STEP 2: Compilar CALCPRIM
        JCL->>COBUCL: EXEC PROC=COBUCL
        COBUCL->>CALCPRIM: Leer SOURCE(CALCPRIM)
        CALCPRIM-->>COBUCL: Código fuente
        COBUCL->>COBUCL: Compilar COBOL<br/>FLAGW,LOAD,SUPMAP
        COBUCL->>LOADLIB: Generar LOADLIB(CALCPRIM)
        LOADLIB-->>JCL: ✓ CALCPRIM compilado
    end
    
    rect rgb(240, 220, 200)
        Note over JCL,LOADLIB: STEP 3: Compilar VALIDPOL
        JCL->>COBUCL: EXEC PROC=COBUCL
        COBUCL->>VALIDPOL: Leer SOURCE(VALIDPOL)
        VALIDPOL-->>COBUCL: Código fuente
        COBUCL->>COBUCL: Compilar COBOL<br/>FLAGW,LOAD,SUPMAP
        COBUCL->>LOADLIB: Generar LOADLIB(VALIDPOL)
        LOADLIB-->>JCL: ✓ VALIDPOL compilado
    end
    
    rect rgb(240, 200, 220)
        Note over JCL,LOADLIB: STEP 4: Compilar REPRPOL
        JCL->>COBUCL: EXEC PROC=COBUCL
        COBUCL->>REPRPOL: Leer SOURCE(REPRPOL)
        REPRPOL-->>COBUCL: Código fuente
        COBUCL->>COBUCL: Compilar COBOL<br/>FLAGW,LOAD,SUPMAP
        COBUCL->>LOADLIB: Generar LOADLIB(REPRPOL)
        LOADLIB-->>JCL: ✓ REPRPOL compilado
    end
    
    Note over JCL: Fin Job COMPILE<br/>RC=0000
```

---

## 📊 Flujo de Reporte Batch (REPRPOL.jcl)

```mermaid
sequenceDiagram
    participant JCL as REPRPOL.jcl
    participant REPRPOL as REPRPOL
    participant VSAM as POLVSAM<br/>(VSAM File)
    participant REPORT as REPROUT<br/>(Report File)
    
    Note over JCL: Inicio Job REPRPOL<br/>(Fin de Mes)
    
    rect rgb(230, 240, 255)
        Note over JCL,REPORT: STEP010: Generar Reporte
        JCL->>REPRPOL: EXEC PGM=REPRPOL
        Note over REPRPOL: INICIALIZAR
        
        REPRPOL->>VSAM: OPEN INPUT (Sequential)
        VSAM-->>REPRPOL: ✓ Archivo abierto
        
        REPRPOL->>REPORT: OPEN OUTPUT
        REPORT-->>REPRPOL: ✓ Archivo creado
        
        REPRPOL->>REPORT: WRITE Título
        REPRPOL->>REPORT: WRITE Fecha Proceso
        REPRPOL->>REPORT: WRITE Separador
        REPRPOL->>REPORT: WRITE Encabezados
        REPRPOL->>REPORT: WRITE Separador
    end
    
    rect rgb(255, 245, 230)
        Note over REPRPOL,REPORT: PROCESAR-POLIZAS (Loop)
        
        loop Para cada póliza en VSAM
            REPRPOL->>VSAM: READ NEXT
            VSAM-->>REPRPOL: POL-RECORD
            
            alt Póliza Activa (A)
                REPRPOL->>REPRPOL: WS-TOT-ACTIVAS + 1
            else Póliza Vencida (V)
                REPRPOL->>REPRPOL: WS-TOT-VENCIDAS + 1
            else Póliza Cancelada (C)
                REPRPOL->>REPRPOL: WS-TOT-CANCELADAS + 1
            end
            
            REPRPOL->>REPRPOL: WS-TOT-POLIZAS + 1
            REPRPOL->>REPRPOL: Acumular WS-SUMA-PRIMAS
            REPRPOL->>REPRPOL: Acumular WS-SUMA-ASEGURADA
            
            REPRPOL->>REPRPOL: Formatear línea detalle
            REPRPOL->>REPORT: WRITE Línea Detalle
        end
        
        Note over REPRPOL: Fin de archivo VSAM
    end
    
    rect rgb(230, 255, 230)
        Note over REPRPOL,REPORT: GENERAR-TOTALES
        
        REPRPOL->>REPORT: WRITE Separador
        REPRPOL->>REPORT: WRITE Total Pólizas
        REPRPOL->>REPORT: WRITE Total Activas
        REPRPOL->>REPORT: WRITE Total Vencidas
        REPRPOL->>REPORT: WRITE Total Canceladas
        REPRPOL->>REPORT: WRITE Separador
        REPRPOL->>REPORT: WRITE Total Primas
        REPRPOL->>REPORT: WRITE Total Suma Asegurada
    end
    
    rect rgb(255, 230, 230)
        Note over REPRPOL,REPORT: FINALIZAR
        
        REPRPOL->>VSAM: CLOSE
        VSAM-->>REPRPOL: ✓ Cerrado
        
        REPRPOL->>REPORT: CLOSE
        REPORT-->>REPRPOL: ✓ Cerrado
        
        REPRPOL-->>JCL: RC=0000
    end
    
    Note over JCL: Fin Job REPRPOL<br/>Reporte generado exitosamente
```

---

## 🔄 Flujo Transaccional CICS (Referencia)

```mermaid
sequenceDiagram
    participant USER as Usuario<br/>(Terminal 3270)
    participant CICS as CICS<br/>(Transacción POL1)
    participant POLMAIN as POLMAIN
    participant VALIDPOL as VALIDPOL
    participant CALCPRIM as CALCPRIM
    participant VSAM as POLVSAM
    participant DB2 as DB2
    
    Note over USER,DB2: Ejemplo: Crear Nueva Póliza (OP='02')
    
    USER->>CICS: Ingresar datos póliza<br/>TRANID: POL1
    CICS->>POLMAIN: CALL con OP='02'
    
    rect rgb(240, 248, 255)
        Note over POLMAIN: INICIALIZAR
        POLMAIN->>VSAM: OPEN I-O
        VSAM-->>POLMAIN: ✓ Abierto
    end
    
    rect rgb(255, 250, 240)
        Note over POLMAIN,VALIDPOL: CREAR-POLIZA
        
        POLMAIN->>VALIDPOL: CALL 'VALIDPOL'<br/>USING POL-RECORD
        
        VALIDPOL->>VALIDPOL: Validar tipo póliza (01-05)
        VALIDPOL->>VALIDPOL: Validar RFC
        VALIDPOL->>VALIDPOL: Validar fechas
        VALIDPOL->>VALIDPOL: Validar montos
        
        alt Validación OK
            VALIDPOL-->>POLMAIN: WS-COD-ERROR = '0000'
        else Error de validación
            VALIDPOL-->>POLMAIN: WS-COD-ERROR = 'Exxx'
            POLMAIN-->>CICS: Error validación
            CICS-->>USER: Mostrar error
            Note over USER,DB2: Fin con error
        end
    end
    
    rect rgb(240, 255, 240)
        Note over POLMAIN,CALCPRIM: Calcular Prima
        
        POLMAIN->>CALCPRIM: CALL 'CALCPRIM'<br/>USING POL-RECORD
        
        CALCPRIM->>CALCPRIM: Calcular edad
        CALCPRIM->>CALCPRIM: Obtener factor edad
        CALCPRIM->>CALCPRIM: Obtener factor tipo
        CALCPRIM->>CALCPRIM: Obtener factor sexo
        CALCPRIM->>CALCPRIM: Prima Base = Suma × 0.001<br/>× FactorEdad × FactorTipo × FactorSexo
        
        alt Edad > 60
            CALCPRIM->>CALCPRIM: Recargo +15%
        end
        
        alt Tipo = '04'
            CALCPRIM->>CALCPRIM: Recargo +10%
        end
        
        alt Suma > 1,000,000
            CALCPRIM->>CALCPRIM: Descuento -5%
        end
        
        CALCPRIM->>CALCPRIM: Prima Final calculada
        CALCPRIM-->>POLMAIN: POL-PRIMA actualizada
    end
    
    rect rgb(255, 240, 245)
        Note over POLMAIN,DB2: Grabar Datos
        
        POLMAIN->>VSAM: WRITE POL-RECORD
        
        alt Write OK
            VSAM-->>POLMAIN: ✓ Grabado
            
            POLMAIN->>DB2: INSERT INTO POLIZAS
            
            alt Insert OK
                DB2-->>POLMAIN: ✓ Insertado
                POLMAIN->>DB2: INSERT INTO AUDITORIA
                DB2-->>POLMAIN: ✓ Auditado
            else Error DB2
                DB2-->>POLMAIN: SQLCODE <> 0
                POLMAIN-->>CICS: Error E102
                CICS-->>USER: Error DB2
            end
        else Error VSAM
            VSAM-->>POLMAIN: File Status <> '00'
            POLMAIN-->>CICS: Error E202
            CICS-->>USER: Error VSAM
        end
    end
    
    rect rgb(245, 245, 255)
        Note over POLMAIN: FINALIZAR
        POLMAIN->>VSAM: CLOSE
        VSAM-->>POLMAIN: ✓ Cerrado
        POLMAIN-->>CICS: RC='0000'
    end
    
    CICS-->>USER: ✓ Póliza creada<br/>Número: XXXXXXXXXX
```

---

## 📝 Descripción de Actores

### Programas COBOL

| Programa | Tipo | Función Principal | Llamado Por |
|----------|------|-------------------|-------------|
| **POLMAIN** | Transaccional CICS | Controlador principal del sistema | CICS (Transacción POL1) |
| **CALCPRIM** | Subprograma | Calcular primas de seguros | POLMAIN |
| **VALIDPOL** | Subprograma | Validar datos de entrada | POLMAIN |
| **REPRPOL** | Batch | Generar reporte mensual | JCL (REPRPOL.jcl) |

### Archivos y Recursos

| Recurso | Tipo | Descripción |
|---------|------|-------------|
| **POLVSAM** | VSAM KSDS | Archivo principal de pólizas (350 bytes/registro) |
| **REPROUT** | Sequential | Archivo de salida del reporte (132 caracteres/línea) |
| **DB2** | Base de datos | Almacenamiento secundario y auditoría |
| **LOADLIB** | PDS | Biblioteca de load modules compilados |

---

## 🔄 Secuencia de Operaciones

### 1. Compilación (COMPILE.jcl)
```
COMPILE.jcl
    ├── STEP: POLMAIN
    │   └── Compila POLMAIN.cbl → LOADLIB(POLMAIN)
    ├── STEP: CALCPRIM
    │   └── Compila CALCPRIM.cbl → LOADLIB(CALCPRIM)
    ├── STEP: VALIDPOL
    │   └── Compila VALIDPOL.cbl → LOADLIB(VALIDPOL)
    └── STEP: REPRPOL
        └── Compila REPRPOL.cbl → LOADLIB(REPRPOL)
```

### 2. Ejecución Batch (REPRPOL.jcl)
```
REPRPOL.jcl
    └── STEP010: REPRPOL
        ├── Abre POLVSAM (Sequential)
        ├── Abre REPROUT (Output)
        ├── Loop: Procesa cada póliza
        │   ├── Lee registro VSAM
        │   ├── Clasifica por estado (A/V/C)
        │   ├── Acumula totales
        │   └── Escribe línea detalle
        ├── Escribe totales finales
        └── Cierra archivos
```

### 3. Transacción CICS (Referencia)
```
POL1 (CICS)
    └── POLMAIN
        ├── Operación '01': CONSULTAR-POLIZA
        │   ├── READ VSAM
        │   └── CALL CALCPRIM (recalcular)
        ├── Operación '02': CREAR-POLIZA
        │   ├── CALL VALIDPOL
        │   ├── CALL CALCPRIM
        │   ├── WRITE VSAM
        │   └── INSERT DB2
        ├── Operación '03': MODIFICAR-POLIZA
        │   ├── READ VSAM
        │   ├── CALL VALIDPOL
        │   ├── CALL CALCPRIM
        │   ├── REWRITE VSAM
        │   └── UPDATE DB2
        └── Operación '04': ELIMINAR-POLIZA
            ├── READ VSAM
            ├── DELETE VSAM
            └── DELETE DB2
```

---

## 📊 Flujo de Datos

```
┌─────────────────────────────────────────────────────────────┐
│                    COMPILE.jcl (Build)                       │
│                                                              │
│  SOURCE(POLMAIN)  ──┐                                       │
│  SOURCE(CALCPRIM) ──┼──► COBUCL ──► LOADLIB(*)             │
│  SOURCE(VALIDPOL) ──┤                                       │
│  SOURCE(REPRPOL)  ──┘                                       │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                  REPRPOL.jcl (Reporting)                     │
│                                                              │
│  POLVSAM (Input) ──► REPRPOL ──► REPROUT (Output)          │
│                         │                                    │
│                         ├──► Contadores                      │
│                         ├──► Acumuladores                    │
│                         └──► Estadísticas                    │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│              CICS Transaction (Online)                       │
│                                                              │
│  Terminal ──► POLMAIN ──┬──► VALIDPOL                       │
│                         ├──► CALCPRIM                        │
│                         ├──► POLVSAM                         │
│                         └──► DB2                             │
└─────────────────────────────────────────────────────────────┘
```

---

## ⚙️ Parámetros de Compilación

Todos los programas se compilan con los mismos parámetros:
```
PARM.COB='FLAGW,LOAD,SUPMAP,SIZE=2048K,BUF=1024K'
```

- **FLAGW**: Warnings habilitados
- **LOAD**: Generar load module
- **SUPMAP**: Suprimir mapa de compilación
- **SIZE=2048K**: Tamaño de memoria para compilador
- **BUF=1024K**: Buffer de compilación

---

## 📅 Programación de Ejecución

| Job | Frecuencia | Horario | Duración Estimada |
|-----|-----------|---------|-------------------|
| COMPILE.jcl | On-demand | N/A | ~5-10 minutos |
| REPRPOL.jcl | Mensual | Último día del mes, 23:00 | ~30-60 minutos |

---

**Documento**: Diagrama de Secuencia JCL v1.0  
**Fecha**: 2024  
**Sistema**: Gestión de Pólizas GNP  
**Plataforma**: IBM z/OS, CICS, DB2, VSAM