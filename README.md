# Sistema Legacy COBOL - Gestión de Pólizas de Seguros

## 📋 Descripción General

Sistema legacy desarrollado en COBOL para la gestión de pólizas de seguros de una aseguradora. Este sistema fue desarrollado originalmente en 1995 y ha sido mantenido con modificaciones mínimas durante casi 30 años.

**⚠️ ADVERTENCIA**: Este es un sistema legacy con todos los problemas típicos de código antiguo sin documentación, diseñado específicamente para demostrar los desafíos de modernización.

## 🏗️ Arquitectura del Sistema

### Componentes Principales

```
DEMO - Cobol/
├── src/cobol/          # Programas COBOL
│   ├── POLMAIN.cbl     # Programa principal (transaccional CICS)
│   ├── CALCPRIM.cbl    # Cálculo de primas
│   ├── VALIDPOL.cbl    # Validación de datos
│   └── REPRPOL.cbl     # Reporte batch
├── copybooks/          # Copybooks compartidos
│   ├── POLIZA.cpy      # Estructura de póliza
│   ├── CLIENTE.cpy     # Estructura de cliente
│   ├── ERRORES.cpy     # Códigos de error
│   └── WORKAREA.cpy    # Variables globales
├── jcl/                # Jobs JCL
│   ├── COMPILE.jcl     # Compilación
│   └── REPRPOL.jcl     # Ejecución batch
├── cics/               # Definiciones CICS
├── db2/                # DDL DB2
└── vsam/               # Definiciones VSAM
```

## 🔧 Tecnologías Utilizadas

- **Lenguaje**: COBOL (COBOL 85)
- **Transaccional**: CICS (Customer Information Control System)
- **Base de Datos**: DB2 + VSAM
- **Batch**: JCL (Job Control Language)
- **Mainframe**: IBM z/OS

## 📊 Flujo de Datos

```
┌─────────────┐
│   Terminal  │
│    CICS     │
└──────┬──────┘
       │
       ▼
┌─────────────┐      ┌──────────────┐
│  POLMAIN    │─────▶│  VALIDPOL    │
│  (Principal)│      │  (Validación)│
└──────┬──────┘      └──────────────┘
       │
       ▼
┌─────────────┐
│  CALCPRIM   │
│  (Cálculo)  │
└──────┬──────┘
       │
       ├─────────────┐
       ▼             ▼
┌──────────┐   ┌──────────┐
│   VSAM   │   │   DB2    │
└──────────┘   └──────────┘
```

## 🚨 Problemas Típicos del Sistema Legacy

### 1. **Falta de Documentación**
- Sin comentarios explicativos
- Lógica de negocio no documentada
- Nombres de variables crípticos (WS-*, POL-*, etc.)
- Sin diagramas de flujo

### 2. **Código Espagueti**
- Uso excesivo de `GO TO`
- Lógica anidada profunda (IF dentro de IF)
- Procedimientos sin separación clara de responsabilidades
- Variables globales compartidas

### 3. **Dependencias Complejas**
- Programas que llaman a otros programas (CALL)
- Copybooks compartidos sin control de versiones
- Dependencias con CICS, DB2 y VSAM simultáneamente
- JCL con rutas hardcodeadas

### 4. **Mantenibilidad Baja**
- Código duplicado en múltiples programas
- Lógica de cálculo compleja sin explicación
- Validaciones dispersas
- Sin pruebas unitarias

### 5. **Problemas de Escalabilidad**
- Archivos VSAM con límites de tamaño
- Sin manejo de concurrencia moderna
- Bloqueos de registros
- Performance dependiente del mainframe

### 6. **Seguridad Limitada**
- Sin encriptación de datos sensibles
- Validaciones básicas
- Sin auditoría completa
- Permisos a nivel de sistema operativo

## 📝 Programas Principales

### POLMAIN.cbl
**Propósito**: Programa principal para gestión de pólizas (CICS)

**Operaciones**:
- `01`: Consultar póliza
- `02`: Crear póliza
- `03`: Modificar póliza
- `04`: Eliminar póliza

**Problemas**:
- Mezcla lógica de presentación y negocio
- Manejo de errores básico
- Sin logging
- Código SQL embebido

### CALCPRIM.cbl
**Propósito**: Cálculo de primas de seguros

**Lógica**:
- Factores por edad (sin documentar)
- Factores por tipo de póliza
- Factores por sexo
- Recargos y descuentos misteriosos

**Problemas**:
- Lógica de negocio hardcodeada
- Sin explicación de fórmulas
- IFs anidados profundos
- Tablas de factores sin mantenimiento

### VALIDPOL.cbl
**Propósito**: Validación de datos de pólizas

**Validaciones**:
- Tipo de póliza
- Datos del asegurado
- Fechas
- Montos

**Problemas**:
- Uso excesivo de GO TO
- Validaciones incompletas
- Sin mensajes descriptivos
- Lógica duplicada

### REPRPOL.cbl
**Propósito**: Generación de reportes batch mensuales

**Funcionalidad**:
- Lee archivo VSAM completo
- Genera reporte de texto
- Calcula totales y estadísticas

**Problemas**:
- Sin paginación
- Formato fijo de 132 caracteres
- Sin opciones de filtrado
- Performance pobre con grandes volúmenes

## 🗄️ Estructuras de Datos

### Archivo VSAM - POLIZAS
- **Organización**: KSDS (Key Sequenced Data Set)
- **Clave primaria**: POL-NUM (10 dígitos)
- **Clave alternativa**: POL-ASEG-RFC (13 caracteres)
- **Tamaño registro**: 350 bytes

### Base de Datos DB2
- **Tabla principal**: POLIZAS.POLIZAS
- **Tablas relacionadas**: CLIENTES, AGENTES, TIPOS_POLIZA
- **Vista**: V_POLIZAS_ACTIVAS

## 🔄 Proceso de Compilación

```bash
# Compilar todos los programas
Submit JCL: COMPILE.jcl

# Instalar en CICS
CEDA INSTALL GROUP(POLIZAS)

# Ejecutar reporte batch
Submit JCL: REPRPOL.jcl
```

## 📈 Códigos de Error

| Código | Descripción |
|--------|-------------|
| 0000   | OK - Sin errores |
| E001   | Póliza no existe |
| E002   | Cliente no existe |
| E003   | Fecha inválida |
| E004   | Prima inválida |
| E005   | Suma asegurada inválida |
| E100   | Error conexión DB2 |
| E101   | Error lectura DB2 |
| E102   | Error escritura DB2 |
| E200   | Error apertura VSAM |
| E201   | Error lectura VSAM |
| E202   | Error escritura VSAM |
| E300   | CICS ABEND |
| E400   | Error llamada programa |
| E999   | Error desconocido |

## 🎯 Objetivos de Modernización

Este sistema legacy es candidato ideal para modernización debido a:

1. **Tecnología obsoleta**: COBOL, CICS, VSAM
2. **Costos de mantenimiento**: Mainframe costoso
3. **Falta de talento**: Pocos desarrolladores COBOL
4. **Limitaciones funcionales**: Difícil agregar nuevas características
5. **Integración**: Difícil integrar con sistemas modernos
6. **Experiencia de usuario**: Terminales 3270 obsoletas

## 🚀 Estrategia de Modernización Propuesta

### Fase 1: Análisis y Documentación
- Análisis de código con herramientas automáticas
- Generación de documentación
- Mapeo de lógica de negocio
- Identificación de dependencias

### Fase 2: Refactoring
- Eliminar GOTOs
- Separar responsabilidades
- Documentar lógica de negocio
- Crear pruebas unitarias

### Fase 3: Migración a Java/Spring Boot
- Convertir COBOL a Java
- Implementar APIs REST
- Migrar DB2 a PostgreSQL/Oracle
- Reemplazar VSAM con base de datos relacional

### Fase 4: Modernización UI
- Desarrollar frontend web (React/Angular)
- Implementar mobile apps
- APIs para integración

### Fase 5: Cloud Migration
- Containerización (Docker/Kubernetes)
- Deploy en cloud (AWS/Azure/IBM Cloud)
- Implementar CI/CD
- Monitoreo y observabilidad

## 📚 Recursos Adicionales

### Copybooks
- `POLIZA.cpy`: Estructura completa de póliza
- `CLIENTE.cpy`: Datos del cliente/asegurado
- `ERRORES.cpy`: Códigos de error del sistema
- `WORKAREA.cpy`: Variables de trabajo compartidas

### JCL Jobs
- `COMPILE.jcl`: Compilación de programas COBOL
- `REPRPOL.jcl`: Ejecución de reporte mensual

### Configuraciones
- `CICS-DEFINITIONS.txt`: Definiciones CICS
- `VSAM-DEFINITIONS.txt`: Definiciones VSAM
- `DB2-DDL.sql`: Scripts DDL de DB2

## ⚠️ Notas Importantes

1. **Este es código legacy intencional**: Contiene todos los anti-patrones típicos
2. **No usar en producción**: Solo para fines educativos y demostración
3. **Problemas conocidos**: Múltiples bugs y vulnerabilidades
4. **Sin soporte**: No hay mantenimiento activo

## 🎓 Uso para Demos

Este proyecto es ideal para demostrar:
- Análisis de código legacy
- Herramientas de modernización
- Conversión COBOL a Java
- Refactoring de código antiguo
- Documentación automática
- Extracción de lógica de negocio
- Migración a arquitecturas modernas

## 📞 Contacto

Para preguntas sobre modernización de sistemas legacy, contactar al equipo de arquitectura.

---

**Última actualización**: 1995 (¡Sí, hace 30 años!)  
**Mantenido por**: Desconocido  
**Documentación**: Esta es la primera vez que se documenta  
**Estado**: Legacy - Requiere modernización urgente