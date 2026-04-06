      * CODIGOS DE ERROR DEL SISTEMA
       01  WS-ERROR-CODES.
           05  ERR-OK               PIC X(04) VALUE '0000'.
           05  ERR-POL-NOEXIST      PIC X(04) VALUE 'E001'.
           05  ERR-CLI-NOEXIST      PIC X(04) VALUE 'E002'.
           05  ERR-FECHA-INV        PIC X(04) VALUE 'E003'.
           05  ERR-PRIMA-INV        PIC X(04) VALUE 'E004'.
           05  ERR-SUMA-INV         PIC X(04) VALUE 'E005'.
           05  ERR-DB2-CONN         PIC X(04) VALUE 'E100'.
           05  ERR-DB2-READ         PIC X(04) VALUE 'E101'.
           05  ERR-DB2-WRITE        PIC X(04) VALUE 'E102'.
           05  ERR-VSAM-OPEN        PIC X(04) VALUE 'E200'.
           05  ERR-VSAM-READ        PIC X(04) VALUE 'E201'.
           05  ERR-VSAM-WRITE       PIC X(04) VALUE 'E202'.
           05  ERR-CICS-ABEND       PIC X(04) VALUE 'E300'.
           05  ERR-PROG-CALL        PIC X(04) VALUE 'E400'.
           05  ERR-UNKNOWN          PIC X(04) VALUE 'E999'.

# Made with Bob
