# Banking App

Aplicatie Java pentru simularea operatiunilor unui sistem bancar, dezvoltata in cadrul cursului PAOJ (Programare Avansata pe Obiecte in Java).

Aplicatia ruleaza in consola si ofera atat un mod interactiv (meniu), cat si un mod demo automat.

## Stack

- Java 21
- PostgreSQL
- JDBC

## Functionalitati implementate

### Clienti
- Adaugare client cu validare unicitate CNP
- Cautare client dupa CNP
- Listare clienti sortati descrescator dupa soldul total al conturilor

### Conturi bancare
- Deschidere cont de trei tipuri: **Curent**, **Economii**, **Credit**
- Depunere si retragere numerar
- Transfer intre doua conturi
- Generare extras de cont pe o perioada
- Aplicare dobanda lunara pe conturi de economii
- Aplicare dobanda lunara pe conturi de credit
- Incasare taxe pentru serviciile bancare active ale unui client

### Carduri
- Emitere card de **debit** (asociat unui cont curent) sau **credit** (asociat unui cont de credit)
- Blocare si deblocare card
- Plata cu cardul (cu verificare limita disponibila pentru carduri de credit)

### Tranzactii
- Inregistrare automata a fiecarei operatiuni (depunere, retragere, transfer, plata card)
- Filtrare tranzactii pe perioada pentru un IBAN dat
- Filtrare tranzactii dupa intervalul sumei (min–max)
- Filtrare tranzactii dupa tip (DEPUNERE, RETRAGERE, TRANSFER, PLATA_CARD)
- Tranzactiile sunt stocate sortat (TreeSet) dupa data si ora

### Servicii bancare
- Servicii disponibile: **Asigurare Card** (15 RON/luna), **Card Virtual** (gratuit), **Internet Banking** (gratuit), **SMS Alert** (2 RON/luna)
- Abonare client la un serviciu (cu validare serviciu deja activ)
- Dezactivare serviciu pentru un client
- Serviciile sunt stocate sortat alfabetic (TreeMap)

### Persistenta si audit
- Persistenta in PostgreSQL prin JDBC simplu
- CRUD pentru clienti, conturi, carduri si tranzactii
- Interogari mai complexe cu JOIN, LEFT JOIN, GROUP BY, SUM, COUNT si LIMIT
- Audit CSV pentru actiunile executate

[Cerințele proiectului PAOJ](docs/cerinte-proiect.pdf)

## Rulare locală în IntelliJ

1. Deschide folderul proiectului in IntelliJ.

2. Adauga driverul PostgreSQL din `lib/postgresql-42.7.7.jar` ca library in proiect.

3. Copiaza `src/main/resources/application.properties.example` in `src/main/resources/application.properties`.

4. Completeaza datele bazei de date in `application.properties`.

5. Creează tabelele într-o bază de date PostgreSQL locală sau în Supabase folosind scriptul:
   ```text
   database/schema.sql
   ```

6. Ruleaza clasa `paoj.banking_app.Main` din IntelliJ.

   La pornire vei alege intre **mod interactiv** (meniu in consola) si **demo automat**.

## Exemplu de rulare

Alege opțiunea `2` pentru a executa demo-ul automat pe o bază locală de test. Demo-ul adaugă clienți și înregistrează operațiuni, apoi afișează un sumar. Fragment dintr-o rulare cu o bază PostgreSQL nouă:

```text
=== SUMAR CONTURI ION ===
  ContCurent      | sold:    3209.50 RON | comision/dobanda: 5.00
  ContEconomii    | sold:   10029.17 RON | comision/dobanda: 0.00
  ContCredit      | sold:    -810.00 RON | comision/dobanda: 15.00

Demo finalizat cu succes.
```

## Structura proiect

```
src/main/java/paoj/banking_app/
├── model/      - Persoana, Client, Angajat, Cont, ContCurent, ContEconomii,
│                 ContCredit, Card, CardDebit, CardCredit, Tranzactie,
│                 ExtrasDeCont, ServiciuBancar, RaportClientBancar,
│                 RaportTranzactieClient
├── enums/      - TipTranzactie, TipServiciu, StatusCard
├── database/   - conexiune JDBC
├── repository/ - repository-uri CRUD JDBC
├── service/    - ClientService, ContService, CardService,
│                 TranzactieService, ServiciuBancarService, AuditService
└── Main.java   - punct de intrare cu meniu interactiv si demo automat
```
