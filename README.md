# Banking App

Aplicatie Spring Boot pentru simularea operatiunilor unui sistem bancar, dezvoltata in cadrul cursului PAOJ (Programare Avansata pe Obiecte in Java).

Aplicatia ruleaza in consola si ofera atat un mod interactiv (meniu), cat si un mod demo automat.

## Stack

- Java 21
- Spring Boot 3.5
- Maven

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

## Setup local

1. Cloneaza repository-ul:
   ```bash
   git clone https://github.com/MihaiPMC/banking-app.git
   cd banking-app
   ```

2. Copiaza fisierul de configurare:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

3. Porneste aplicatia:
   ```bash
   ./mvnw spring-boot:run
   ```

   La pornire vei alege intre **mod interactiv** (meniu in consola) si **demo automat**.

## Comenzi utile

```bash
./mvnw clean install    # build complet
./mvnw spring-boot:run  # porneste aplicatia
./mvnw test             # ruleaza testele
```

## Structura proiect

```
src/main/java/paoj/banking_app/
├── model/      - Persoana, Client, Angajat, Cont, ContCurent, ContEconomii,
│                 ContCredit, Card, CardDebit, CardCredit, Tranzactie,
│                 ExtrasDeCont, ServiciuBancar
├── enums/      - TipTranzactie, TipServiciu, StatusCard
├── service/    - ClientService, ContService, CardService,
│                 TranzactieService, ServiciuBancarService
└── Main.java   - punct de intrare cu meniu interactiv si demo automat
```
