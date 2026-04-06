      * AREA DE TRABAJO COMPARTIDA - VARIABLES GLOBALES
       01  WS-WORK-AREA.
           05  WS-FECHA-HOY         PIC 9(08).
           05  WS-HORA-ACT          PIC 9(06).
           05  WS-USUARIO           PIC X(08).
           05  WS-TERMINAL          PIC X(04).
           05  WS-CONTADOR          PIC 9(05) VALUE ZERO.
           05  WS-ACUMULADOR        PIC 9(11)V99 VALUE ZERO.
           05  WS-SW-ERROR          PIC X(01) VALUE 'N'.
           05  WS-COD-ERROR         PIC X(04) VALUE SPACES.
           05  WS-MSG-ERROR         PIC X(80) VALUE SPACES.
           05  WS-SQLCODE           PIC S9(09) COMP.
           05  WS-DB2-STATUS        PIC X(02).
           05  WS-VSAM-STATUS       PIC X(02).
           05  WS-CICS-RESP         PIC S9(08) COMP.
           05  WS-EOF-FLAG          PIC X(01) VALUE 'N'.
               88  WS-EOF           VALUE 'Y'.
               88  WS-NOT-EOF       VALUE 'N'.
           05  WS-TEMP-FIELD        PIC X(100).
           05  WS-TEMP-NUM          PIC 9(15)V99.
           05  WS-IDX               PIC 9(04) COMP.
           05  WS-SUB               PIC 9(04) COMP.

# Made with Bob
