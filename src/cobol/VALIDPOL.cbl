       IDENTIFICATION DIVISION.
       PROGRAM-ID. VALIDPOL.
      * VALIDACION DE POLIZAS
      
       ENVIRONMENT DIVISION.
       
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       COPY WORKAREA.
       COPY ERRORES.
       
       01  WS-VALIDACION.
           05  WS-FECHA-NUM         PIC 9(08).
           05  WS-ANO               PIC 9(04).
           05  WS-MES               PIC 9(02).
           05  WS-DIA               PIC 9(02).
           05  WS-RFC-TEMP          PIC X(13).
           05  WS-SUMA-TEMP         PIC 9(11)V99.
           
       LINKAGE SECTION.
       COPY POLIZA.
       01  LS-ERROR-CODE            PIC X(04).
       
       PROCEDURE DIVISION USING POL-RECORD LS-ERROR-CODE.
       
       INICIO.
           MOVE ERR-OK TO LS-ERROR-CODE
           PERFORM VALIDAR-TIPO
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO FIN-PROGRAMA
           END-IF
           PERFORM VALIDAR-ASEGURADO
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO FIN-PROGRAMA
           END-IF
           PERFORM VALIDAR-FECHAS
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO FIN-PROGRAMA
           END-IF
           PERFORM VALIDAR-MONTOS
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO FIN-PROGRAMA
           END-IF.
           
       FIN-PROGRAMA.
           GOBACK.
           
       VALIDAR-TIPO.
           IF POL-TIPO NOT = '01' AND
              POL-TIPO NOT = '02' AND
              POL-TIPO NOT = '03' AND
              POL-TIPO NOT = '04' AND
              POL-TIPO NOT = '05'
               MOVE ERR-PRIMA-INV TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-ASEGURADO.
      * VALIDAR NOMBRE
           IF POL-ASEG-NOM = SPACES
               MOVE ERR-CLI-NOEXIST TO LS-ERROR-CODE
               GO TO VALIDAR-ASEGURADO-FIN
           END-IF
           
      * VALIDAR RFC - SIN ALGORITMO REAL
           MOVE POL-ASEG-RFC TO WS-RFC-TEMP
           IF WS-RFC-TEMP = SPACES
               MOVE ERR-CLI-NOEXIST TO LS-ERROR-CODE
               GO TO VALIDAR-ASEGURADO-FIN
           END-IF
           
      * VALIDAR FECHA NACIMIENTO
           MOVE POL-ASEG-FN TO WS-FECHA-NUM
           IF WS-FECHA-NUM = ZERO
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-ASEGURADO-FIN
           END-IF
           
           MOVE WS-FECHA-NUM(1:4) TO WS-ANO
           MOVE WS-FECHA-NUM(5:2) TO WS-MES
           MOVE WS-FECHA-NUM(7:2) TO WS-DIA
           
           IF WS-ANO < 1900 OR WS-ANO > 2024
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-ASEGURADO-FIN
           END-IF
           
           IF WS-MES < 01 OR WS-MES > 12
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-ASEGURADO-FIN
           END-IF
           
           IF WS-DIA < 01 OR WS-DIA > 31
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-ASEGURADO-FIN.
           EXIT.
           
       VALIDAR-FECHAS.
           MOVE POL-FEC-INI TO WS-FECHA-NUM
           PERFORM VALIDAR-FORMATO-FECHA
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO VALIDAR-FECHAS-FIN
           END-IF
           
           MOVE POL-FEC-FIN TO WS-FECHA-NUM
           PERFORM VALIDAR-FORMATO-FECHA
           IF LS-ERROR-CODE NOT = ERR-OK
               GO TO VALIDAR-FECHAS-FIN
           END-IF
           
      * FECHA FIN DEBE SER MAYOR A FECHA INICIO
           IF POL-FEC-FIN <= POL-FEC-INI
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-FECHAS-FIN.
           EXIT.
           
       VALIDAR-FORMATO-FECHA.
           IF WS-FECHA-NUM = ZERO
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-FORMATO-FECHA-FIN
           END-IF
           
           MOVE WS-FECHA-NUM(1:4) TO WS-ANO
           MOVE WS-FECHA-NUM(5:2) TO WS-MES
           MOVE WS-FECHA-NUM(7:2) TO WS-DIA
           
           IF WS-ANO < 2000 OR WS-ANO > 2050
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-FORMATO-FECHA-FIN
           END-IF
           
           IF WS-MES < 01 OR WS-MES > 12
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-FORMATO-FECHA-FIN
           END-IF
           
           IF WS-DIA < 01 OR WS-DIA > 31
               MOVE ERR-FECHA-INV TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-FORMATO-FECHA-FIN.
           EXIT.
           
       VALIDAR-MONTOS.
      * VALIDAR SUMA ASEGURADA
           MOVE POL-SUMA-ASEG TO WS-SUMA-TEMP
           IF WS-SUMA-TEMP <= ZERO
               MOVE ERR-SUMA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-MONTOS-FIN
           END-IF
           
           IF WS-SUMA-TEMP > 99999999999.99
               MOVE ERR-SUMA-INV TO LS-ERROR-CODE
               GO TO VALIDAR-MONTOS-FIN
           END-IF
           
      * VALIDAR PRIMA
           IF POL-PRIMA < ZERO
               MOVE ERR-PRIMA-INV TO LS-ERROR-CODE
           END-IF.
           
       VALIDAR-MONTOS-FIN.
           EXIT.

* Made with Bob
