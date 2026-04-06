       IDENTIFICATION DIVISION.
       PROGRAM-ID. REPRPOL.
      * REPORTE DE POLIZAS - PROCESO BATCH
      * GENERA REPORTE MENSUAL DE POLIZAS ACTIVAS
      
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT POLIZA-FILE ASSIGN TO POLVSAM
               ORGANIZATION IS INDEXED
               ACCESS MODE IS SEQUENTIAL
               RECORD KEY IS POL-NUM
               FILE STATUS IS WS-VSAM-STATUS.
               
           SELECT REPORTE-FILE ASSIGN TO REPROUT
               ORGANIZATION IS LINE SEQUENTIAL
               FILE STATUS IS WS-REPORT-STATUS.
               
       DATA DIVISION.
       FILE SECTION.
       FD  POLIZA-FILE.
       COPY POLIZA.
       
       FD  REPORTE-FILE.
       01  REPORTE-LINE             PIC X(132).
       
       WORKING-STORAGE SECTION.
       COPY WORKAREA.
       
       01  WS-REPORT-STATUS         PIC X(02).
       01  WS-CONTADORES.
           05  WS-TOT-POLIZAS       PIC 9(07) VALUE ZERO.
           05  WS-TOT-ACTIVAS       PIC 9(07) VALUE ZERO.
           05  WS-TOT-VENCIDAS      PIC 9(07) VALUE ZERO.
           05  WS-TOT-CANCELADAS    PIC 9(07) VALUE ZERO.
           
       01  WS-ACUMULADORES.
           05  WS-SUMA-PRIMAS       PIC 9(13)V99 VALUE ZERO.
           05  WS-SUMA-ASEGURADA    PIC 9(15)V99 VALUE ZERO.
           
       01  WS-LINEAS-REPORTE.
           05  WS-LINEA-TITULO.
               10  FILLER           PIC X(50) VALUE
                   '          REPORTE DE POLIZAS - ASEGURADORA XYZ'.
               10  FILLER           PIC X(82) VALUE SPACES.
           05  WS-LINEA-FECHA.
               10  FILLER           PIC X(20) VALUE 
                   'FECHA DE PROCESO: '.
               10  WS-LIN-FECHA     PIC X(10).
               10  FILLER           PIC X(102) VALUE SPACES.
           05  WS-LINEA-SEPARADOR   PIC X(132) VALUE ALL '-'.
           05  WS-LINEA-ENCABEZADO.
               10  FILLER           PIC X(12) VALUE 'NUM POLIZA'.
               10  FILLER           PIC X(05) VALUE 'TIPO'.
               10  FILLER           PIC X(42) VALUE 'ASEGURADO'.
               10  FILLER           PIC X(12) VALUE 'FEC INICIO'.
               10  FILLER           PIC X(12) VALUE 'FEC FIN'.
               10  FILLER           PIC X(15) VALUE 'PRIMA'.
               10  FILLER           PIC X(17) VALUE 'SUMA ASEGURADA'.
               10  FILLER           PIC X(07) VALUE 'ESTADO'.
               10  FILLER           PIC X(10) VALUE SPACES.
           05  WS-LINEA-DETALLE.
               10  WS-DET-NUM       PIC Z(9)9.
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-TIPO      PIC X(02).
               10  FILLER           PIC X(03) VALUE SPACES.
               10  WS-DET-ASEG      PIC X(40).
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-FINI      PIC 9999/99/99.
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-FFIN      PIC 9999/99/99.
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-PRIMA     PIC ZZZ,ZZZ,ZZ9.99.
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-SUMA      PIC ZZZ,ZZZ,ZZZ,ZZ9.99.
               10  FILLER           PIC X(02) VALUE SPACES.
               10  WS-DET-ESTADO    PIC X(01).
               10  FILLER           PIC X(09) VALUE SPACES.
           05  WS-LINEA-TOTAL.
               10  FILLER           PIC X(20) VALUE 
                   'TOTAL POLIZAS: '.
               10  WS-TOT-POL-EDIT  PIC ZZZ,ZZ9.
               10  FILLER           PIC X(106) VALUE SPACES.
           05  WS-LINEA-PRIMAS.
               10  FILLER           PIC X(20) VALUE 
                   'TOTAL PRIMAS: '.
               10  WS-TOT-PRI-EDIT  PIC ZZZ,ZZZ,ZZZ,ZZ9.99.
               10  FILLER           PIC X(98) VALUE SPACES.
               
       PROCEDURE DIVISION.
       
       MAIN-PROCESO.
           PERFORM INICIALIZAR
           PERFORM PROCESAR-POLIZAS
           PERFORM GENERAR-TOTALES
           PERFORM FINALIZAR
           STOP RUN.
           
       INICIALIZAR.
           OPEN INPUT POLIZA-FILE
           IF WS-VSAM-STATUS NOT = '00'
               DISPLAY 'ERROR ABRIENDO ARCHIVO VSAM: ' 
                       WS-VSAM-STATUS
               STOP RUN
           END-IF
           
           OPEN OUTPUT REPORTE-FILE
           IF WS-REPORT-STATUS NOT = '00'
               DISPLAY 'ERROR ABRIENDO ARCHIVO REPORTE: '
                       WS-REPORT-STATUS
               CLOSE POLIZA-FILE
               STOP RUN
           END-IF
           
           PERFORM ESCRIBIR-ENCABEZADOS.
           
       ESCRIBIR-ENCABEZADOS.
           WRITE REPORTE-LINE FROM WS-LINEA-TITULO
           MOVE WS-FECHA-HOY TO WS-LIN-FECHA
           WRITE REPORTE-LINE FROM WS-LINEA-FECHA
           WRITE REPORTE-LINE FROM WS-LINEA-SEPARADOR
           WRITE REPORTE-LINE FROM WS-LINEA-ENCABEZADO
           WRITE REPORTE-LINE FROM WS-LINEA-SEPARADOR.
           
       PROCESAR-POLIZAS.
           PERFORM LEER-POLIZA
           PERFORM UNTIL WS-EOF
               ADD 1 TO WS-TOT-POLIZAS
               PERFORM CLASIFICAR-POLIZA
               PERFORM FORMATEAR-DETALLE
               WRITE REPORTE-LINE FROM WS-LINEA-DETALLE
               PERFORM ACUMULAR-TOTALES
               PERFORM LEER-POLIZA
           END-PERFORM.
           
       LEER-POLIZA.
           READ POLIZA-FILE
               AT END
                   SET WS-EOF TO TRUE
               NOT AT END
                   CONTINUE
           END-READ.
           
       CLASIFICAR-POLIZA.
           EVALUATE POL-ESTADO
               WHEN 'A'
                   ADD 1 TO WS-TOT-ACTIVAS
               WHEN 'V'
                   ADD 1 TO WS-TOT-VENCIDAS
               WHEN 'C'
                   ADD 1 TO WS-TOT-CANCELADAS
           END-EVALUATE.
           
       FORMATEAR-DETALLE.
           MOVE POL-NUM TO WS-DET-NUM
           MOVE POL-TIPO TO WS-DET-TIPO
           MOVE POL-ASEG-NOM TO WS-DET-ASEG
           
      * FORMATEAR FECHAS
           STRING POL-FEC-INI(1:4) '/' 
                  POL-FEC-INI(5:2) '/'
                  POL-FEC-INI(7:2)
               DELIMITED BY SIZE INTO WS-DET-FINI
           END-STRING
           
           STRING POL-FEC-FIN(1:4) '/' 
                  POL-FEC-FIN(5:2) '/'
                  POL-FEC-FIN(7:2)
               DELIMITED BY SIZE INTO WS-DET-FFIN
           END-STRING
           
           MOVE POL-PRIMA TO WS-DET-PRIMA
           MOVE POL-SUMA-ASEG TO WS-DET-SUMA
           MOVE POL-ESTADO TO WS-DET-ESTADO.
           
       ACUMULAR-TOTALES.
           ADD POL-PRIMA TO WS-SUMA-PRIMAS
           ADD POL-SUMA-ASEG TO WS-SUMA-ASEGURADA.
           
       GENERAR-TOTALES.
           WRITE REPORTE-LINE FROM WS-LINEA-SEPARADOR
           MOVE WS-TOT-POLIZAS TO WS-TOT-POL-EDIT
           WRITE REPORTE-LINE FROM WS-LINEA-TOTAL
           MOVE WS-SUMA-PRIMAS TO WS-TOT-PRI-EDIT
           WRITE REPORTE-LINE FROM WS-LINEA-PRIMAS
           
           WRITE REPORTE-LINE FROM SPACES
           MOVE 'POLIZAS ACTIVAS: ' TO REPORTE-LINE(1:20)
           MOVE WS-TOT-ACTIVAS TO REPORTE-LINE(21:7)
           WRITE REPORTE-LINE
           
           MOVE 'POLIZAS VENCIDAS: ' TO REPORTE-LINE(1:20)
           MOVE WS-TOT-VENCIDAS TO REPORTE-LINE(21:7)
           WRITE REPORTE-LINE
           
           MOVE 'POLIZAS CANCELADAS: ' TO REPORTE-LINE(1:20)
           MOVE WS-TOT-CANCELADAS TO REPORTE-LINE(21:7)
           WRITE REPORTE-LINE.
           
       FINALIZAR.
           CLOSE POLIZA-FILE
           CLOSE REPORTE-FILE
           DISPLAY 'PROCESO COMPLETADO'
           DISPLAY 'TOTAL POLIZAS PROCESADAS: ' WS-TOT-POLIZAS.

* Made with Bob
