      * CLIENTE - DATOS GENERALES
       01  CLI-REC.
           05  CLI-ID               PIC 9(08).
           05  CLI-NOM              PIC X(40).
           05  CLI-APE1             PIC X(40).
           05  CLI-APE2             PIC X(40).
           05  CLI-RFC              PIC X(13).
           05  CLI-CURP             PIC X(18).
           05  CLI-FN               PIC 9(08).
           05  CLI-SEX              PIC X(01).
           05  CLI-EDO-CIV          PIC X(01).
           05  CLI-DIR.
               10  CLI-CALLE        PIC X(50).
               10  CLI-NUM-EXT      PIC X(10).
               10  CLI-NUM-INT      PIC X(10).
               10  CLI-COL          PIC X(40).
               10  CLI-CP           PIC 9(05).
               10  CLI-CIUDAD       PIC X(40).
               10  CLI-EDO          PIC X(30).
           05  CLI-TEL              PIC X(15).
           05  CLI-EMAIL            PIC X(60).
           05  CLI-STATUS           PIC X(01).
           05  CLI-FEC-ALTA         PIC 9(08).
           05  CLI-FEC-ULT-MOD      PIC 9(08).
           05  FILLER               PIC X(30).

# Made with Bob
