      * POLIZA COPYBOOK - SIN DOCUMENTACION
       01  POL-RECORD.
           05  POL-NUM              PIC 9(10).
           05  POL-TIPO             PIC X(02).
           05  POL-ASEG.
               10  POL-ASEG-NOM     PIC X(40).
               10  POL-ASEG-APE     PIC X(40).
               10  POL-ASEG-RFC     PIC X(13).
               10  POL-ASEG-FN      PIC 9(08).
               10  POL-ASEG-SEX     PIC X(01).
           05  POL-DATOS.
               10  POL-FEC-INI      PIC 9(08).
               10  POL-FEC-FIN      PIC 9(08).
               10  POL-PRIMA        PIC 9(09)V99.
               10  POL-SUMA-ASEG    PIC 9(11)V99.
               10  POL-ESTADO       PIC X(01).
               10  POL-AGENTE       PIC 9(06).
           05  POL-BENEF.
               10  POL-BEN-NOM      PIC X(40).
               10  POL-BEN-RFC      PIC X(13).
               10  POL-BEN-PORC     PIC 9(03).
           05  POL-FILLER           PIC X(50).

# Made with Bob
