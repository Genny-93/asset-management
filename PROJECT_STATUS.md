# Project Status

## Diagramma ER

**Employee**: ID (Primary Key), Nome, Cognome, Email, Matricola(Unique)\
**Device**: ID (Primary Key), Numero Seriale, Tipo, Marca, Modello, Stato Attuale\
**Assegnazione**: ID (Primary Key), Id_Employee (FK), Id_Device (FK), Data Inizio, Data Chiusura