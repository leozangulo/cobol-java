       IDENTIFICATION DIVISION.
       PROGRAM-ID. CALCPRIM.
      * CALCULO DE PRIMAS - SIN DOCUMENTACION
      
       ENVIRONMENT DIVISION.
       
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       COPY WORKAREA.
       
       01  WS-CALC-VARS.
           05  WS-EDAD              PIC 9(03).
           05  WS-FACTOR-EDAD       PIC 9V9999.
           05  WS-FACTOR-TIPO       PIC 9V9999.
           05  WS-FACTOR-SEXO       PIC 9V9999.
           05  WS-PRIMA-BASE        PIC 9(09)V99.
           05  WS-RECARGO           PIC 9(09)V99.
           05  WS-DESCUENTO         PIC 9(09)V99.
           05  WS-ANO-ACT           PIC 9(04).
           05  WS-ANO-NAC           PIC 9(04).
           05  WS-MES-ACT           PIC 9(02).
           05  WS-MES-NAC           PIC 9(02).
           
       01  WS-TABLAS.
           05  WS-TAB-EDAD OCCURS 100 TIMES.
               10  WS-TAB-FACTOR    PIC 9V9999.
           05  WS-TAB-TIPO.
               10  FILLER           PIC 9V9999 VALUE 1.0000.
               10  FILLER           PIC 9V9999 VALUE 1.2500.
               10  FILLER           PIC 9V9999 VALUE 1.5000.
               10  FILLER           PIC 9V9999 VALUE 2.0000.
               10  FILLER           PIC 9V9999 VALUE 2.5000.
               
       LINKAGE SECTION.
       COPY POLIZA.
       
       PROCEDURE DIVISION USING POL-RECORD.
       
       MAIN-CALC.
           PERFORM CALCULAR-EDAD
           PERFORM OBTENER-FACTORES
           PERFORM CALCULAR-PRIMA-BASE
           PERFORM APLICAR-AJUSTES
           PERFORM CALCULAR-PRIMA-FINAL
           GOBACK.
           
       CALCULAR-EDAD.
           MOVE WS-FECHA-HOY(1:4) TO WS-ANO-ACT
           MOVE WS-FECHA-HOY(5:2) TO WS-MES-ACT
           MOVE POL-ASEG-FN(1:4) TO WS-ANO-NAC
           MOVE POL-ASEG-FN(5:2) TO WS-MES-NAC
           
           COMPUTE WS-EDAD = WS-ANO-ACT - WS-ANO-NAC
           
           IF WS-MES-ACT < WS-MES-NAC
               SUBTRACT 1 FROM WS-EDAD
           END-IF.
           
       OBTENER-FACTORES.
      * FACTOR POR EDAD - LOGICA COMPLEJA SIN EXPLICACION
           IF WS-EDAD < 18
               MOVE 0.5000 TO WS-FACTOR-EDAD
           ELSE
               IF WS-EDAD < 25
                   MOVE 0.8000 TO WS-FACTOR-EDAD
               ELSE
                   IF WS-EDAD < 35
                       MOVE 1.0000 TO WS-FACTOR-EDAD
                   ELSE
                       IF WS-EDAD < 45
                           MOVE 1.3000 TO WS-FACTOR-EDAD
                       ELSE
                           IF WS-EDAD < 55
                               MOVE 1.8000 TO WS-FACTOR-EDAD
                           ELSE
                               IF WS-EDAD < 65
                                   MOVE 2.5000 TO WS-FACTOR-EDAD
                               ELSE
                                   MOVE 3.5000 TO WS-FACTOR-EDAD
                               END-IF
                           END-IF
                       END-IF
                   END-IF
               END-IF
           END-IF
           
      * FACTOR POR TIPO DE POLIZA
           EVALUATE POL-TIPO
               WHEN '01'
                   MOVE 1.0000 TO WS-FACTOR-TIPO
               WHEN '02'
                   MOVE 1.2500 TO WS-FACTOR-TIPO
               WHEN '03'
                   MOVE 1.5000 TO WS-FACTOR-TIPO
               WHEN '04'
                   MOVE 2.0000 TO WS-FACTOR-TIPO
               WHEN OTHER
                   MOVE 1.0000 TO WS-FACTOR-TIPO
           END-EVALUATE
           
      * FACTOR POR SEXO
           IF POL-ASEG-SEX = 'M'
               MOVE 1.1000 TO WS-FACTOR-SEXO
           ELSE
               MOVE 1.0000 TO WS-FACTOR-SEXO
           END-IF.
           
       CALCULAR-PRIMA-BASE.
           COMPUTE WS-PRIMA-BASE = 
               (POL-SUMA-ASEG * 0.001) *
               WS-FACTOR-EDAD *
               WS-FACTOR-TIPO *
               WS-FACTOR-SEXO.
               
       APLICAR-AJUSTES.
      * RECARGOS Y DESCUENTOS - LOGICA DE NEGOCIO OSCURA
           MOVE ZERO TO WS-RECARGO
           MOVE ZERO TO WS-DESCUENTO
           
           IF POL-SUMA-ASEG > 1000000
               COMPUTE WS-DESCUENTO = WS-PRIMA-BASE * 0.05
           END-IF
           
           IF WS-EDAD > 60
               COMPUTE WS-RECARGO = WS-PRIMA-BASE * 0.15
           END-IF
           
           IF POL-TIPO = '04'
               COMPUTE WS-RECARGO = WS-RECARGO + 
                   (WS-PRIMA-BASE * 0.10)
           END-IF.
           
       CALCULAR-PRIMA-FINAL.
           COMPUTE POL-PRIMA = WS-PRIMA-BASE + 
                               WS-RECARGO - 
                               WS-DESCUENTO.

* Made with Bob
