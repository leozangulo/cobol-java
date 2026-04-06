# Arquitectura Técnica - Sistema de Gestión de Pólizas GNP

## 📐 Visión General de la Arquitectura

Este documento describe la arquitectura técnica del sistema legacy de gestión de pólizas desarrollado en COBOL para GNP (Grupo Nacional Provincial).

## 🏛️ Arquitectura de Capas

```
┌─────────────────────────────────────────────────────────────┐
│                    CAPA DE PRESENTACIÓN                      │
│                  (Terminales 3270 - CICS)                    │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                   CAPA DE APLICACIÓN                         │
│                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   POLMAIN    │  │   CALCPRIM   │  │   VALIDPOL   │     │
│  │  (Principal) │  │   (Cálculo)  │  │ (Validación) │     │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘     │
│         │                  │                  │              │
│         └──────────────────┴──────────────────┘              │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                   CAPA DE DATOS                              │
│                                                              │
│  ┌──────────────┐              ┌──────────────┐            │
│  │     VSAM     │              │     DB2      │            │
│  │  (Archivos)  │              │ (Relacional) │            │
│  └──────────────┘              └──────────────┘            │
└─────────────────────────────────────────────────────────────┘
```

## 🔧 Componentes del Sistema

### 1. Programas COBOL

#### POLMAIN.cbl - Programa Principal
- **Tipo**: Transaccional CICS
- **Función**: Controlador principal del sistema
- **Operaciones**:
  - `01`: Consultar póliza
  - `02`: Crear póliza nueva
  - `03`: Modificar póliza existente
  - `04`: Eliminar póliza
- **Dependencias**:
  - CALCPRIM (cálculo de primas)
  - VALIDPOL (validación de datos)
  - VSAM (almacenamiento primario)
  - DB2 (almacenamiento secundario)

#### CALCPRIM.cbl - Motor de Cálculo
- **Tipo**: Subprograma
- **Función**: Calcular primas de seguros
- **Algoritmo**:
  ```
  Prima Base = (Suma Asegurada × 0.001) × Factor Edad × Factor Tipo × Factor Sexo
  Prima Final = Prima Base + Recargos - Descuentos
  ```
- **Factores de Cálculo**:
  - **Edad**: 0.5000 a 3.5000
  - **Tipo de Póliza**: 1.0000 a 2.5000
  - **Sexo**: M=1.1000, F=1.0000
  - **Recargos**: Edad >60 (+15%), Tipo 04 (+10%)
  - **Descuentos**: Suma >$1,000,000 (-5%)

#### VALIDPOL.cbl - Motor de Validación
- **Tipo**: Subprograma
- **Función**: Validar datos de entrada
- **Validaciones**:
  - Tipo de póliza (01-05)
  - Datos del asegurado (nombre, RFC)
  - Fechas (formato, rangos, coherencia)
  - Montos (suma asegurada, prima)
- **Uso de GO TO**: Patrón legacy para manejo de errores

#### REPRPOL.cbl - Generador de Reportes
- **Tipo**: Batch
- **Función**: Reporte mensual de pólizas
- **Proceso**:
  1. Lee archivo VSAM completo (secuencial)
  2. Clasifica pólizas por estado
  3. Acumula totales y estadísticas
  4. Genera reporte de 132 caracteres
- **Salida**: Archivo de texto con formato fijo

### 2. Copybooks (Estructuras de Datos)

#### POLIZA.cpy
```cobol
01  POL-RECORD.
    05  POL-NUM              PIC 9(10).      * Clave primaria
    05  POL-TIPO             PIC X(02).      * 01-05
    05  POL-ASEG.                            * Datos asegurado
        10  POL-ASEG-NOM     PIC X(40).
        10  POL-ASEG-APE     PIC X(40).
        10  POL-ASEG-RFC     PIC X(13).      * Clave alternativa
        10  POL-ASEG-FN      PIC 9(08).      * YYYYMMDD
        10  POL-ASEG-SEX     PIC X(01).      * M/F
    05  POL-DATOS.
        10  POL-FEC-INI      PIC 9(08).
        10  POL-FEC-FIN      PIC 9(08).
        10  POL-PRIMA        PIC 9(09)V99.
        10  POL-SUMA-ASEG    PIC 9(11)V99.
        10  POL-ESTADO       PIC X(01).      * A/V/C
        10  POL-AGENTE       PIC 9(06).
    05  POL-BENEF.
        10  POL-BEN-NOM      PIC X(40).
        10  POL-BEN-RFC      PIC X(13).
        10  POL-BEN-PORC     PIC 9(03).
```

**Tamaño Total**: 350 bytes

#### CLIENTE.cpy
- Estructura completa de cliente
- Incluye dirección completa
- Datos de contacto
- Información demográfica

#### ERRORES.cpy
- Códigos de error estandarizados
- Rango E001-E999
- Categorías: Negocio, DB2, VSAM, CICS, Sistema

#### WORKAREA.cpy
- Variables globales compartidas
- Flags de control
- Contadores y acumuladores
- Status codes (VSAM, DB2, CICS)

### 3. Almacenamiento de Datos

#### VSAM (Virtual Storage Access Method)
```
Archivo: PROD.POLIZAS.VSAM
Tipo: KSDS (Key Sequenced Data Set)
Organización: Indexed
Tamaño Registro: 350 bytes
Clave Primaria: POL-NUM (10 bytes, offset 0)
Clave Alternativa: POL-ASEG-RFC (13 bytes, offset 92)
Espacio: 100 cilindros primarios, 50 secundarios
CI Size: 4096 bytes (data), 2048 bytes (index)
```

**Características**:
- Acceso directo por número de póliza
- Acceso alternativo por RFC
- Compartido entre CICS y Batch
- Sin recuperación automática

#### DB2 (Base de Datos Relacional)
```sql
-- Tablas Principales
POLIZAS.POLIZAS          -- Pólizas (espejo de VSAM)
POLIZAS.CLIENTES         -- Catálogo de clientes
POLIZAS.AGENTES          -- Catálogo de agentes
POLIZAS.TIPOS_POLIZA     -- Tipos de póliza
POLIZAS.AUDITORIA        -- Log de cambios

-- Vista Principal
POLIZAS.V_POLIZAS_ACTIVAS -- Pólizas activas con joins
```

**Estrategia de Sincronización**:
- VSAM: Almacenamiento primario (performance)
- DB2: Almacenamiento secundario (reporting, integridad)
- Sincronización: En cada operación de escritura

### 4. CICS (Customer Information Control System)

#### Transacción POL1
```
TRANID: POL1
Programa: POLMAIN
TWA Size: 1024 bytes
Priority: 1
Status: ENABLED
```

#### Recursos CICS
- **Programas**: POLMAIN, CALCPRIM, VALIDPOL
- **Archivos**: POLVSAM
- **Tablas Temporales**: POLTEMP
- **Grupo**: POLIZAS

### 5. JCL (Job Control Language)

#### COMPILE.jcl
- Compila todos los programas COBOL
- Usa procedimiento COBUCL
- Genera load modules en PROD.COBOL.LOADLIB

#### REPRPOL.jcl
- Ejecuta reporte mensual
- Lee VSAM completo
- Genera archivo de salida
- Programado para fin de mes

## 🔄 Flujos de Proceso

### Flujo de Creación de Póliza

```
1. Usuario ingresa datos en terminal 3270
   ↓
2. CICS invoca POLMAIN con operación '02'
   ↓
3. POLMAIN llama VALIDPOL
   ├─ Si error → Retorna código error
   └─ Si OK → Continúa
   ↓
4. POLMAIN llama CALCPRIM
   └─ Calcula prima según factores
   ↓
5. POLMAIN escribe en VSAM
   ├─ Si error → Retorna E202
   └─ Si OK → Continúa
   ↓
6. POLMAIN inserta en DB2
   ├─ Si error → Retorna E102
   └─ Si OK → Retorna 0000
   ↓
7. CICS retorna control a terminal
```

### Flujo de Consulta de Póliza

```
1. Usuario ingresa número de póliza
   ↓
2. CICS invoca POLMAIN con operación '01'
   ↓
3. POLMAIN lee VSAM por clave
   ├─ Si no existe → Retorna E001
   └─ Si existe → Continúa
   ↓
4. POLMAIN llama CALCPRIM (recalcula prima)
   ↓
5. POLMAIN retorna datos a terminal
   ↓
6. CICS formatea y muestra en pantalla
```

### Flujo de Reporte Batch

```
1. JCL REPRPOL.jcl se ejecuta (fin de mes)
   ↓
2. REPRPOL abre VSAM en modo secuencial
   ↓
3. Loop: Lee cada registro
   ├─ Clasifica por estado (A/V/C)
   ├─ Acumula totales
   └─ Formatea línea de detalle
   ↓
4. Escribe totales finales
   ↓
5. Cierra archivos
   ↓
6. Genera notificación de completado
```

## 🔐 Seguridad

### Niveles de Seguridad

1. **Sistema Operativo (RACF)**
   - Control de acceso a datasets
   - Permisos de ejecución de programas

2. **CICS**
   - Seguridad transaccional
   - Control de recursos

3. **DB2**
   - Grants específicos por usuario
   - Usuario CICSUSER con permisos limitados

### Limitaciones de Seguridad

- ❌ Sin encriptación de datos
- ❌ Sin validación de RFC real
- ❌ Sin auditoría completa
- ❌ Passwords en claro (si aplica)

## 📊 Performance

### Características de Performance

**VSAM**:
- Acceso directo: ~5ms
- Acceso secuencial: ~100 registros/segundo
- Buffer pool: 256KB

**DB2**:
- Queries simples: ~10-50ms
- Inserts: ~20-100ms
- Índices: POL_NUM (clustered), POL_RFC, POL_ESTADO

**CICS**:
- Tiempo respuesta típico: 100-500ms
- Concurrencia: Hasta 100 usuarios simultáneos
- TWA: 1024 bytes por transacción

### Cuellos de Botella

1. **VSAM**: Sin compresión, espacio fijo
2. **DB2**: Sincronización en cada operación
3. **CICS**: TWA limitado
4. **Batch**: Lectura secuencial completa

## 🔧 Configuración del Entorno

### Datasets Requeridos

```
PROD.COBOL.SOURCE        - Código fuente COBOL
PROD.COBOL.COPYLIB       - Copybooks
PROD.COBOL.LOADLIB       - Load modules
PROD.POLIZAS.VSAM        - Archivo VSAM
PROD.REPORTES.POLIZAS    - Reportes generados
```

### Variables de Entorno

```
CICS Region: CICSPROD
DB2 Subsystem: DB2P
VSAM Catalog: USERCAT.PROD
```

## 📈 Escalabilidad

### Límites Actuales

- **VSAM**: ~1,000,000 registros (100 cilindros)
- **CICS**: ~100 usuarios concurrentes
- **DB2**: Limitado por tablespace (5000 cilindros)
- **Batch**: ~4 horas para 1M registros

### Estrategias de Escalamiento

1. **Vertical**: Más recursos mainframe (costoso)
2. **Horizontal**: No soportado en arquitectura actual
3. **Modernización**: Migrar a arquitectura distribuida

## 🔄 Mantenimiento

### Tareas Regulares

- **Diario**: Backup de VSAM
- **Semanal**: Reorganización de VSAM
- **Mensual**: Reporte batch, limpieza de logs
- **Anual**: Revisión de capacidad

### Procedimientos de Emergencia

1. **Caída de CICS**: Restart automático
2. **Corrupción VSAM**: Restore desde backup
3. **Error DB2**: Resincronización manual
4. **ABEND**: Análisis de dump

## 📝 Notas Técnicas

### Problemas Conocidos

1. **Sincronización VSAM-DB2**: No transaccional
2. **Manejo de errores**: Básico, sin rollback completo
3. **Concurrencia**: Bloqueos a nivel de registro
4. **Logging**: Mínimo, sin trazabilidad completa

### Dependencias Críticas

- IBM z/OS 2.x o superior
- CICS TS 5.x o superior
- DB2 11.x o superior
- COBOL Enterprise 6.x

---

**Documento**: Arquitectura Técnica v1.0  
**Fecha**: 2024  
**Autor**: Equipo de Documentación  
**Estado**: Sistema Legacy - Requiere Modernización