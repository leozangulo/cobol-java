       IDENTIFICATION DIVISION.
       PROGRAM-ID. POLMAIN.
      * PROGRAMA PRINCIPAL DE GESTION DE POLIZAS
      * AUTOR: DESCONOCIDO
      * FECHA: 1995
      * ULTIMA MODIFICACION: ???
      
       ENVIRONMENT DIVISION.
       CONFIGURATION SECTION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT POLIZA-FILE ASSIGN TO POLVSAM
               ORGANIZATION IS INDEXED
               ACCESS MODE IS DYNAMIC
               RECORD KEY IS POL-NUM
               FILE STATUS IS WS-VSAM-STATUS.
               
       DATA DIVISION.
       FILE SECTION.
       FD  POLIZA-FILE.
       COPY POLIZA.
       
       WORKING-STORAGE SECTION.
       COPY WORKAREA.
       COPY ERRORES.
       COPY CLIENTE.
       
       01  WS-POLIZA-TEMP.
           COPY POLIZA.
           
       01  WS-FLAGS.
           05  WS-PRIMERA-VEZ       PIC X VALUE 'S'.
           05  WS-PROCESO-OK        PIC X VALUE 'N'.
           
       LINKAGE SECTION.
       01  LS-OPERACION             PIC X(02).
       01  LS-POLIZA-NUM            PIC 9(10).
       01  LS-RETURN-CODE           PIC X(04).
       
       PROCEDURE DIVISION USING LS-OPERACION 
                                LS-POLIZA-NUM
                                LS-RETURN-CODE.
       
       MAIN-PROCESS.
           PERFORM INICIALIZAR
           EVALUATE LS-OPERACION
               WHEN '01'
                   PERFORM CONSULTAR-POLIZA
               WHEN '02'
                   PERFORM CREAR-POLIZA
               WHEN '03'
                   PERFORM MODIFICAR-POLIZA
               WHEN '04'
                   PERFORM ELIMINAR-POLIZA
               WHEN OTHER
                   MOVE ERR-UNKNOWN TO LS-RETURN-CODE
           END-EVALUATE
           PERFORM FINALIZAR
           GOBACK.
           
       INICIALIZAR.
           MOVE FUNCTION CURRENT-DATE(1:8) TO WS-FECHA-HOY
           MOVE FUNCTION CURRENT-DATE(9:6) TO WS-HORA-ACT
           OPEN I-O POLIZA-FILE
           IF WS-VSAM-STATUS NOT = '00'
               MOVE ERR-VSAM-OPEN TO LS-RETURN-CODE
               PERFORM FINALIZAR
               STOP RUN
           END-IF.
           
       CONSULTAR-POLIZA.
           MOVE LS-POLIZA-NUM TO POL-NUM
           READ POLIZA-FILE
               INVALID KEY
                   MOVE ERR-POL-NOEXIST TO LS-RETURN-CODE
                   MOVE 'N' TO WS-PROCESO-OK
               NOT INVALID KEY
                   MOVE ERR-OK TO LS-RETURN-CODE
                   MOVE 'S' TO WS-PROCESO-OK
                   CALL 'CALCPRIM' USING POL-RECORD
           END-READ.
           
       CREAR-POLIZA.
      * VALIDAR DATOS PRIMERO
           CALL 'VALIDPOL' USING POL-RECORD WS-COD-ERROR
           IF WS-COD-ERROR NOT = ERR-OK
               MOVE WS-COD-ERROR TO LS-RETURN-CODE
               GO TO CREAR-POLIZA-FIN
           END-IF
           
      * CALCULAR PRIMA
           CALL 'CALCPRIM' USING POL-RECORD
           
      * GRABAR EN VSAM
           MOVE LS-POLIZA-NUM TO POL-NUM
           WRITE POL-RECORD
               INVALID KEY
                   MOVE ERR-VSAM-WRITE TO LS-RETURN-CODE
               NOT INVALID KEY
                   MOVE ERR-OK TO LS-RETURN-CODE
                   PERFORM GRABAR-DB2
           END-WRITE.
           
       CREAR-POLIZA-FIN.
           EXIT.
           
       MODIFICAR-POLIZA.
           MOVE LS-POLIZA-NUM TO POL-NUM
           READ POLIZA-FILE
               INVALID KEY
                   MOVE ERR-POL-NOEXIST TO LS-RETURN-CODE
               NOT INVALID KEY
                   CALL 'VALIDPOL' USING POL-RECORD WS-COD-ERROR
                   IF WS-COD-ERROR = ERR-OK
                       CALL 'CALCPRIM' USING POL-RECORD
                       REWRITE POL-RECORD
                           INVALID KEY
                               MOVE ERR-VSAM-WRITE TO LS-RETURN-CODE
                           NOT INVALID KEY
                               MOVE ERR-OK TO LS-RETURN-CODE
                               PERFORM ACTUALIZAR-DB2
                       END-REWRITE
                   ELSE
                       MOVE WS-COD-ERROR TO LS-RETURN-CODE
                   END-IF
           END-READ.
           
       ELIMINAR-POLIZA.
           MOVE LS-POLIZA-NUM TO POL-NUM
           DELETE POLIZA-FILE
               INVALID KEY
                   MOVE ERR-POL-NOEXIST TO LS-RETURN-CODE
               NOT INVALID KEY
                   MOVE ERR-OK TO LS-RETURN-CODE
                   PERFORM ELIMINAR-DB2
           END-DELETE.
           
       GRABAR-DB2.
           EXEC SQL
               INSERT INTO POLIZAS
               (POL_NUM, POL_TIPO, POL_ASEG_NOM, POL_FEC_INI,
                POL_PRIMA, POL_SUMA_ASEG, POL_ESTADO)
               VALUES
               (:POL-NUM, :POL-TIPO, :POL-ASEG-NOM, :POL-FEC-INI,
                :POL-PRIMA, :POL-SUMA-ASEG, :POL-ESTADO)
           END-EXEC
           
           IF SQLCODE NOT = 0
               MOVE ERR-DB2-WRITE TO LS-RETURN-CODE
           END-IF.
           
       ACTUALIZAR-DB2.
           EXEC SQL
               UPDATE POLIZAS
               SET POL_PRIMA = :POL-PRIMA,
                   POL_SUMA_ASEG = :POL-SUMA-ASEG,
                   POL_ESTADO = :POL-ESTADO
               WHERE POL_NUM = :POL-NUM
           END-EXEC
           
           IF SQLCODE NOT = 0
               MOVE ERR-DB2-WRITE TO LS-RETURN-CODE
           END-IF.
           
       ELIMINAR-DB2.
           EXEC SQL
               DELETE FROM POLIZAS
               WHERE POL_NUM = :POL-NUM
           END-EXEC
           
           IF SQLCODE NOT = 0
               MOVE ERR-DB2-WRITE TO LS-RETURN-CODE
           END-IF.
           
       FINALIZAR.
           CLOSE POLIZA-FILE.

* Made with Bob
