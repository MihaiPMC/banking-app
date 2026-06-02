package paoj.banking_app;

import paoj.banking_app.enums.TipServiciu;
import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.*;
import paoj.banking_app.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main
{
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static TranzactieService tranzactieService;
    private static ContService contService;
    private static ClientService clientService;
    private static CardService cardService;
    private static ServiciuBancarService serviciuBancarService;

    public static void main(String[] args)
    {
        tranzactieService = new TranzactieService();
        contService = new ContService(tranzactieService);
        clientService = new ClientService();
        cardService = new CardService(contService, tranzactieService);
        serviciuBancarService = new ServiciuBancarService();

        System.out.println("╔══════════════════════════════╗");
        System.out.println("║        BANKING APP           ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Mod interactiv           ║");
        System.out.println("║  2. Demo automat             ║");
        System.out.println("╚══════════════════════════════╝");
        int mod = citesteInt("Alegere: ");

        if (mod == 2)
        {
            ruleazaDemo();
            return;
        }

        boolean running = true;
        while (running)
        {
            afiseazaMeniuPrincipal();
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> meniuClienti();
                case 2 -> meniuConturi();
                case 3 -> meniuCarduri();
                case 4 -> meniuTranzactii();
                case 5 -> meniuServicii();
                case 0 ->
                {
                    System.out.println("La revedere!");
                    running = false;
                }
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void ruleazaDemo()
    {
        Client ion = new Client("1900101123456", "Popescu", "Ion", "ion@email.com", "0722000001", LocalDate.of(1990, 1, 1));
        Client maria = new Client("2950202654321", "Ionescu", "Maria", "maria@email.com", "0733000002", LocalDate.of(1995, 2, 2));
        Angajat andrei = new Angajat("1850303789012", "Dumitrescu", "Andrei", "andrei@banca.ro", "0744000003", LocalDate.of(1985, 3, 3), "Consultant Bancar", 8000.0);

        clientService.adaugaClient(ion);
        clientService.adaugaClient(maria);

        System.out.println("=== PERSOANE INREGISTRATE ===");
        System.out.println(ion);
        System.out.println(maria);
        System.out.println(andrei);

        System.out.println("\n=== 1. DESCHIDERE CONTURI (toate 3 tipurile) ===");
        Cont contCurentIon = contService.deschideCont(ion, "CURENT", "RON");
        Cont contEconomiiIon = contService.deschideCont(ion, "ECONOMII", "RON");
        Cont contCreditIon = contService.deschideCont(ion, "CREDIT", "RON");
        Cont contCurentMaria = contService.deschideCont(maria, "CURENT", "RON");
        System.out.println("Deschis: " + contCurentIon);
        System.out.println("Deschis: " + contEconomiiIon);
        System.out.println("Deschis: " + contCreditIon);
        System.out.println("Deschis: " + contCurentMaria);

        System.out.println("\n=== 2. DEPUNERE ===");
        contService.depune(contCurentIon.getIban(), 5000.0);
        contService.depune(contEconomiiIon.getIban(), 10000.0);
        contService.depune(contCurentMaria.getIban(), 3000.0);
        System.out.println("Dupa depunere 5000 RON: " + contCurentIon);
        System.out.println("Dupa depunere 10000 RON: " + contEconomiiIon);
        System.out.println("Dupa depunere 3000 RON: " + contCurentMaria);

        System.out.println("\n=== 3. RETRAGERE ===");
        contService.retrage(contCurentIon.getIban(), 1000.0);
        System.out.println("Dupa retragere 1000 RON: " + contCurentIon);

        System.out.println("\n=== 4. TRANSFER ===");
        contService.transfer(contCurentIon.getIban(), contCurentMaria.getIban(), 500.0);
        System.out.println("Sursa dupa transfer: " + contCurentIon);
        System.out.println("Destinatie dupa transfer: " + contCurentMaria);

        System.out.println("\n=== 5. EMITERE CARD DEBIT SI CREDIT ===");
        Card cardDebit = cardService.emiteCard(contCurentIon.getIban(), "DEBIT");
        Card cardCredit = cardService.emiteCard(contCreditIon.getIban(), "CREDIT");
        System.out.println("Emis: " + cardDebit);
        System.out.println("Emis: " + cardCredit);

        System.out.println("\n=== 6. BLOCARE / DEBLOCARE CARD ===");
        cardService.blocheazaCard(cardDebit.getNumarCard());
        System.out.println("Dupa blocare: " + cardDebit);
        cardService.deblocheazaCard(cardDebit.getNumarCard());
        System.out.println("Dupa deblocare: " + cardDebit);

        System.out.println("\n=== 7. PLATA CU CARDUL ===");
        cardService.platesteCuCardul(cardDebit.getNumarCard(), 200.0, "Cumparaturi supermarket");
        cardService.platesteCuCardul(cardDebit.getNumarCard(), 75.50, "Abonament transport");
        System.out.println("Cont dupa plati cu card debit: " + contCurentIon);

        System.out.println("\n=== 7b. PLATA CU CARDUL DE CREDIT ===");
        cardService.platesteCuCardul(cardCredit.getNumarCard(), 800.0, "Laptop");
        System.out.println("Cont credit dupa plata 800 RON: " + contCreditIon);

        System.out.println("\n=== 8. EXTRAS DE CONT ===");
        ExtrasDeCont extras = contService.getExtras(
                contCurentIon.getIban(),
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        extras.afiseaza();

        System.out.println("\n=== 9. CALCUL DOBANZI LUNARE (conturi economii) ===");
        System.out.println("Inainte: " + contEconomiiIon);
        contService.calculeazaDobanziLunare();
        System.out.printf("Dupa dobanda lunara (%.1f%% / 12): %s%n",
                ((ContEconomii) contEconomiiIon).getDobandaAnuala(), contEconomiiIon);

        System.out.println("\n=== 10. DOBANDA LUNARA CARD CREDIT ===");
        System.out.println("Inainte: " + contCreditIon);
        contService.calculeazaDobanziCredit();
        System.out.printf("Dupa dobanda lunara credit (%.1f%% / 12): %s%n",
                ((ContCredit) contCreditIon).getDobandaCredit(), contCreditIon);

        System.out.println("\n=== 11. SERVICII BANCARE ===");
        serviciuBancarService.aplicaPentruServiciu(ion, TipServiciu.INTERNET_BANKING);
        serviciuBancarService.aplicaPentruServiciu(ion, TipServiciu.SMS_ALERT);
        serviciuBancarService.aplicaPentruServiciu(maria, TipServiciu.CARD_VIRTUAL);
        serviciuBancarService.aplicaPentruServiciu(ion, TipServiciu.ASIGURARE_CARD);
        System.out.println("Servicii Ion inainte dezactivare: " + ion.getServicii());
        serviciuBancarService.dezactiveazaServiciu(ion, "SMS Alert");
        System.out.println("Servicii Ion dupa dezactivare SMS Alert: " + ion.getServicii());
        System.out.println("Servicii Maria: " + maria.getServicii());

        System.out.println("\n=== 12. INCASARE TAXE SERVICII ===");
        System.out.println("Cont curent Ion inainte: " + contCurentIon);
        contService.incaseazaTaxeServicii(ion, contCurentIon.getIban());
        System.out.println("Cont curent Ion dupa incasare taxe: " + contCurentIon);

        System.out.println("\n=== 13. CLIENTI SORTATI DESCRESCATOR DUPA SOLD TOTAL ===");
        List<Client> sortati = clientService.getClientiSortatiDupaSold();
        for (Client c : sortati)
        {
            System.out.printf("  %-30s | sold total: %.2f RON%n", c.getPrenume() + " " + c.getNume(), c.getSoldTotal());
        }

        System.out.println("\n=== 14. CAUTARE TRANZACTII ===");
        System.out.println("-- Dupa suma (50 - 600 RON):");
        List<Tranzactie> dupaSuma = tranzactieService.cautaDupaSuma(50, 600);
        for (Tranzactie t : dupaSuma)
        {
            System.out.println("  " + t);
        }
        System.out.println("-- Dupa tip DEPUNERE:");
        List<Tranzactie> dupaDepunere = tranzactieService.getTranzactiiDupaTip(TipTranzactie.DEPUNERE);
        for (Tranzactie t : dupaDepunere)
        {
            System.out.println("  " + t);
        }
        System.out.println("-- Dupa tip PLATA_CARD:");
        List<Tranzactie> dupaPlata = tranzactieService.getTranzactiiDupaTip(TipTranzactie.PLATA_CARD);
        for (Tranzactie t : dupaPlata)
        {
            System.out.println("  " + t);
        }
        System.out.println("-- Dupa interval (azi) pentru contul curent al lui Ion:");
        List<Tranzactie> dupaInterval = tranzactieService.getTranzactiiPerioada(
                contCurentIon.getIban(), LocalDate.now(), LocalDate.now()
        );
        for (Tranzactie t : dupaInterval)
        {
            System.out.println("  " + t);
        }

        System.out.println("\n=== 15. RAPOARTE DIN BAZA DE DATE ===");
        System.out.println("-- Sold total pe client:");
        for (Map.Entry<String, Double> entry : contService.getSoldTotalPeClientDinBazaDeDate().entrySet())
        {
            System.out.printf("  %-30s | %.2f RON%n", entry.getKey(), entry.getValue());
        }
        System.out.println("-- Conturi cu sold peste 3000 RON:");
        for (Cont c : contService.cautaConturiCuSoldPesteDinBazaDeDate(3000))
        {
            System.out.printf("  %-12s | %s | %.2f %s%n", c.getClass().getSimpleName(), c.getIban(), c.getSold(), c.getMoneda());
        }
        System.out.println("-- Volum tranzactii pe tip:");
        for (Map.Entry<TipTranzactie, Double> entry : tranzactieService.getVolumTranzactiiPeTipDinBazaDeDate().entrySet())
        {
            System.out.printf("  %-12s | %.2f RON%n", entry.getKey(), entry.getValue());
        }
        System.out.println("-- Tranzactii peste 1000 RON:");
        for (Tranzactie t : tranzactieService.cautaTranzactiiMariDinBazaDeDate(1000))
        {
            System.out.println("  " + t);
        }
        System.out.println("-- Raport clienti, conturi si carduri:");
        for (RaportClientBancar raport : contService.getRaportClientiCuConturiSiCarduriDinBazaDeDate())
        {
            System.out.printf("  %-30s | conturi: %2d | carduri: %2d | sold total: %.2f RON%n",
                    raport.getClient(), raport.getNumarConturi(), raport.getNumarCarduri(), raport.getSoldTotal());
        }
        System.out.println("-- Tranzactii cu clienti sursa/destinatie:");
        for (RaportTranzactieClient raport : tranzactieService.getRaportTranzactiiCuClientiDinBazaDeDate(100))
        {
            String destinatie = raport.getClientDestinatie() == null ? "-" : raport.getClientDestinatie();
            System.out.printf("  %-12s | %10.2f | sursa: %-25s | destinatie: %s%n",
                    raport.getTip(), raport.getSuma(), raport.getClientSursa(), destinatie);
        }

        System.out.println("\n=== SERVICII DISPONIBILE IN BANCA (sortate alfabetic) ===");
        for (ServiciuBancar s : serviciuBancarService.getServiciiDisponibile().values())
        {
            System.out.println("  " + s);
        }

        System.out.println("\n=== SUMAR CONTURI ION ===");
        for (Cont c : ion.getConturi())
        {
            System.out.printf("  %-15s | sold: %10.2f %s | comision/dobanda: %.2f%n",
                    c.getClass().getSimpleName(), c.getSold(), c.getMoneda(), c.calculeazaComision());
        }

        System.out.println("\nDemo finalizat cu succes.");
    }

    private static void afiseazaMeniuPrincipal()
    {
        System.out.println();
        System.out.println("╔══════════════════════════════╗");
        System.out.println("║        BANKING APP           ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Gestionare Clienti       ║");
        System.out.println("║  2. Gestionare Conturi       ║");
        System.out.println("║  3. Gestionare Carduri       ║");
        System.out.println("║  4. Tranzactii               ║");
        System.out.println("║  5. Servicii Bancare         ║");
        System.out.println("║  0. Iesire                   ║");
        System.out.println("╚══════════════════════════════╝");
    }

    private static void meniuClienti()
    {
        boolean running = true;
        while (running)
        {
            System.out.println();
            System.out.println("=== GESTIONARE CLIENTI ===");
            System.out.println("  1. Adauga client nou");
            System.out.println("  2. Listeaza toti clientii");
            System.out.println("  3. Cauta client dupa CNP");
            System.out.println("  4. Clienti sortati dupa sold total");
            System.out.println("  0. Inapoi");
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> adaugaClient();
                case 2 -> listeazaClienti();
                case 3 -> cautaClientDupaCnp();
                case 4 -> clientiSortatiDupaSold();
                case 0 -> running = false;
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void adaugaClient()
    {
        System.out.println("--- Adauga client nou ---");
        String cnp = citesteString("CNP (13 cifre): ");
        String nume = citesteString("Nume: ");
        String prenume = citesteString("Prenume: ");
        String email = citesteString("Email: ");
        String telefon = citesteString("Telefon: ");
        LocalDate dataNasterii = citesteData("Data nasterii (dd-MM-yyyy): ");
        if (dataNasterii == null)
        {
            return;
        }
        try
        {
            Client client = new Client(cnp, nume, prenume, email, telefon, dataNasterii);
            clientService.adaugaClient(client);
            System.out.println("[OK] Client adaugat: " + client);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void listeazaClienti()
    {
        List<Client> clienti = clientService.getClienti();
        if (clienti.isEmpty())
        {
            System.out.println("  (niciun client inregistrat)");
            return;
        }
        System.out.println("--- Lista clienti ---");
        for (Client c : clienti)
        {
            System.out.printf("  %-40s | sold total: %.2f RON%n",
                    c.getPrenume() + " " + c.getNume() + " [" + c.getCnp() + "]",
                    c.getSoldTotal());
        }
    }

    private static void cautaClientDupaCnp()
    {
        String cnp = citesteString("CNP: ");
        try
        {
            Client c = clientService.getClientByCnp(cnp);
            System.out.println("  Gasit: " + c);
            System.out.println("  Conturi:");
            for (Cont cont : c.getConturi())
            {
                System.out.printf("    %-15s | IBAN: %s | sold: %.2f %s%n",
                        cont.getClass().getSimpleName(), cont.getIban(), cont.getSold(), cont.getMoneda());
            }
            System.out.println("  Servicii active: " + c.getServicii());
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private static void clientiSortatiDupaSold()
    {
        List<Client> sortati = clientService.getClientiSortatiDupaSold();
        if (sortati.isEmpty())
        {
            System.out.println("  (niciun client inregistrat)");
            return;
        }
        System.out.println("--- Clienti sortati descrescator dupa sold total ---");
        int rang = 1;
        for (Client c : sortati)
        {
            System.out.printf("  %2d. %-30s | %.2f RON%n",
                    rang++, c.getPrenume() + " " + c.getNume(), c.getSoldTotal());
        }
    }

    private static void meniuConturi()
    {
        boolean running = true;
        while (running)
        {
            System.out.println();
            System.out.println("=== GESTIONARE CONTURI ===");
            System.out.println("  1. Deschide cont");
            System.out.println("  2. Depune suma");
            System.out.println("  3. Retrage suma");
            System.out.println("  4. Transfer intre conturi");
            System.out.println("  5. Extras de cont");
            System.out.println("  6. Aplica dobanzi anuale (conturi economii)");
            System.out.println("  7. Aplica dobanzi lunare (conturi economii)");
            System.out.println("  8. Aplica dobanzi lunare (conturi credit)");
            System.out.println("  9. Incaseaza taxe servicii bancare client");
            System.out.println(" 10. Listeaza toate conturile");
            System.out.println("  0. Inapoi");
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> deschideCont();
                case 2 -> depuneSuma();
                case 3 -> retragereSuma();
                case 4 -> transfer();
                case 5 -> extrasDeCont();
                case 6 -> calculeazaDobanzi();
                case 7 -> calculeazaDobanziLunare();
                case 8 -> calculeazaDobanziCredit();
                case 9 -> incaseazaTaxeServicii();
                case 10 -> listeazaConturi();
                case 0 -> running = false;
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void deschideCont()
    {
        System.out.println("--- Deschide cont nou ---");
        String cnp = citesteString("CNP titular: ");
        Client titular;
        try
        {
            titular = clientService.getClientByCnp(cnp);
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
            return;
        }
        System.out.println("  Tip cont: CURENT / ECONOMII / CREDIT");
        String tip = citesteString("Tip: ").toUpperCase();
        String moneda = citesteString("Moneda (ex: RON, EUR): ").toUpperCase();
        try
        {
            Cont cont = contService.deschideCont(titular, tip, moneda);
            System.out.println("[OK] Cont deschis: " + cont);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void depuneSuma()
    {
        String iban = citesteString("IBAN cont: ");
        double suma = citesteDouble("Suma de depus: ");
        try
        {
            contService.depune(iban, suma);
            System.out.println("[OK] Depunere efectuata.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void retragereSuma()
    {
        String iban = citesteString("IBAN cont: ");
        double suma = citesteDouble("Suma de retras: ");
        try
        {
            contService.retrage(iban, suma);
            System.out.println("[OK] Retragere efectuata.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void transfer()
    {
        String ibanSursa = citesteString("IBAN sursa: ");
        String ibanDest = citesteString("IBAN destinatie: ");
        double suma = citesteDouble("Suma de transferat: ");
        try
        {
            contService.transfer(ibanSursa, ibanDest, suma);
            System.out.println("[OK] Transfer efectuat.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void extrasDeCont()
    {
        String iban = citesteString("IBAN cont: ");
        LocalDate start = citesteData("Data start (dd-MM-yyyy): ");
        if (start == null)
        {
            return;
        }
        LocalDate end = citesteData("Data sfarsit (dd-MM-yyyy): ");
        if (end == null)
        {
            return;
        }
        try
        {
            ExtrasDeCont extras = contService.getExtras(iban, start, end);
            extras.afiseaza();
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void calculeazaDobanzi()
    {
        contService.calculeazaDobanzi();
        System.out.println("[OK] Dobanda anuala aplicata la toate conturile de economii.");
    }

    private static void calculeazaDobanziLunare()
    {
        contService.calculeazaDobanziLunare();
        System.out.println("[OK] Dobanda lunara (dobanda_anuala / 12) aplicata la toate conturile de economii.");
    }

    private static void calculeazaDobanziCredit()
    {
        contService.calculeazaDobanziCredit();
        System.out.println("[OK] Dobanda lunara aplicata pe toate conturile de credit cu sold negativ.");
    }

    private static void incaseazaTaxeServicii()
    {
        String cnp = citesteString("CNP client: ");
        Client client;
        try
        {
            client = clientService.getClientByCnp(cnp);
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
            return;
        }
        String iban = citesteString("IBAN cont din care se incaseaza taxele: ");
        try
        {
            contService.incaseazaTaxeServicii(client, iban);
            System.out.println("[OK] Taxe servicii incasate din contul " + iban + ".");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void listeazaConturi()
    {
        Map<String, Cont> conturi = contService.getConturi();
        if (conturi.isEmpty())
        {
            System.out.println("  (niciun cont deschis)");
            return;
        }
        System.out.println("--- Toate conturile ---");
        for (Cont c : conturi.values())
        {
            System.out.printf("  %-15s | IBAN: %-24s | sold: %10.2f %-3s | titular: %s %s%n",
                    c.getClass().getSimpleName(), c.getIban(), c.getSold(), c.getMoneda(),
                    c.getTitular().getPrenume(), c.getTitular().getNume());
        }
    }

    private static void meniuCarduri()
    {
        boolean running = true;
        while (running)
        {
            System.out.println();
            System.out.println("=== GESTIONARE CARDURI ===");
            System.out.println("  1. Emite card");
            System.out.println("  2. Blocheaza card");
            System.out.println("  3. Deblocheaza card");
            System.out.println("  4. Plata cu cardul");
            System.out.println("  5. Listeaza toate cardurile");
            System.out.println("  0. Inapoi");
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> emiteCard();
                case 2 -> blocheazaCard();
                case 3 -> deblocheazaCard();
                case 4 -> plataCuCard();
                case 5 -> listeazaCarduri();
                case 0 -> running = false;
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void emiteCard()
    {
        String iban = citesteString("IBAN cont asociat: ");
        System.out.println("  Tip card: DEBIT / CREDIT");
        String tip = citesteString("Tip: ").toUpperCase();
        try
        {
            Card card = cardService.emiteCard(iban, tip);
            System.out.println("[OK] Card emis: " + card);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void blocheazaCard()
    {
        String numar = citesteString("Numar card: ");
        try
        {
            cardService.blocheazaCard(numar);
            System.out.println("[OK] Card blocat.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void deblocheazaCard()
    {
        String numar = citesteString("Numar card: ");
        try
        {
            cardService.deblocheazaCard(numar);
            System.out.println("[OK] Card deblocat.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void plataCuCard()
    {
        String numar = citesteString("Numar card: ");
        double suma = citesteDouble("Suma: ");
        String descriere = citesteString("Descriere plata: ");
        try
        {
            cardService.platesteCuCardul(numar, suma, descriere);
            System.out.println("[OK] Plata efectuata.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void listeazaCarduri()
    {
        Map<String, Card> carduri = cardService.getCarduri();
        if (carduri.isEmpty())
        {
            System.out.println("  (niciun card emis)");
            return;
        }
        System.out.println("--- Toate cardurile ---");
        for (Card c : carduri.values())
        {
            System.out.printf("  %-12s | nr: %s | status: %-7s | IBAN: %s%n",
                    c.getClass().getSimpleName(), c.getNumarCard(), c.getStatus(), c.getContAsociat().getIban());
        }
    }

    private static void meniuTranzactii()
    {
        boolean running = true;
        while (running)
        {
            System.out.println();
            System.out.println("=== TRANZACTII ===");
            System.out.println("  1. Cauta dupa suma (interval)");
            System.out.println("  2. Cauta dupa tip");
            System.out.println("  3. Cauta dupa IBAN si interval de date");
            System.out.println("  4. Listeaza toate tranzactiile");
            System.out.println("  0. Inapoi");
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> cautaTranzactiiDupaSuma();
                case 2 -> cautaTranzactiiDupaTip();
                case 3 -> cautaTranzactiiDupaIbanSiPeriada();
                case 4 -> listeazaTranzactii();
                case 0 -> running = false;
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void cautaTranzactiiDupaSuma()
    {
        double min = citesteDouble("Suma minima: ");
        double max = citesteDouble("Suma maxima: ");
        try
        {
            List<Tranzactie> rezultat = tranzactieService.cautaDupaSuma(min, max);
            afiseazaTranzactii(rezultat);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void cautaTranzactiiDupaTip()
    {
        System.out.println("  Tipuri disponibile: DEPUNERE, RETRAGERE, TRANSFER, PLATA_CARD");
        String tipStr = citesteString("Tip: ").toUpperCase();
        try
        {
            TipTranzactie tip = TipTranzactie.valueOf(tipStr);
            List<Tranzactie> rezultat = tranzactieService.getTranzactiiDupaTip(tip);
            afiseazaTranzactii(rezultat);
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("[!] Tip necunoscut: " + tipStr);
        }
    }

    private static void cautaTranzactiiDupaIbanSiPeriada()
    {
        String iban = citesteString("IBAN cont: ");
        LocalDate start = citesteData("Data start (dd-MM-yyyy): ");
        if (start == null)
        {
            return;
        }
        LocalDate end = citesteData("Data sfarsit (dd-MM-yyyy): ");
        if (end == null)
        {
            return;
        }
        try
        {
            List<Tranzactie> rezultat = tranzactieService.getTranzactiiPerioada(iban, start, end);
            afiseazaTranzactii(rezultat);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void listeazaTranzactii()
    {
        List<Tranzactie> toate = List.copyOf(tranzactieService.getTranzactii());
        afiseazaTranzactii(toate);
    }

    private static void afiseazaTranzactii(List<Tranzactie> lista)
    {
        if (lista.isEmpty())
        {
            System.out.println("  (nicio tranzactie gasita)");
            return;
        }
        System.out.printf("  %-12s | %-19s | %10s | %-24s | %s%n",
                "TIP", "DATA/ORA", "SUMA", "IBAN SURSA", "DESCRIERE");
        System.out.println("  " + "-".repeat(85));
        for (Tranzactie t : lista)
        {
            System.out.printf("  %-12s | %-19s | %10.2f | %-24s | %s%n",
                    t.getTip(),
                    t.getDataOra().format(DATE_TIME_FORMAT),
                    t.getSuma(),
                    t.getContSursa().getIban(),
                    t.getDescriere());
        }
    }

    private static void meniuServicii()
    {
        boolean running = true;
        while (running)
        {
            System.out.println();
            System.out.println("=== SERVICII BANCARE ===");
            System.out.println("  1. Aplica pentru serviciu");
            System.out.println("  2. Dezactiveaza serviciu");
            System.out.println("  3. Servicii disponibile in banca");
            System.out.println("  4. Serviciile unui client");
            System.out.println("  0. Inapoi");
            int optiune = citesteInt("Optiune: ");
            switch (optiune)
            {
                case 1 -> aplicaPentruServiciu();
                case 2 -> dezactiveazaServiciu();
                case 3 -> afiseazaServiciiDisponibile();
                case 4 -> serviciiClient();
                case 0 -> running = false;
                default -> System.out.println("[!] Optiune invalida.");
            }
        }
    }

    private static void aplicaPentruServiciu()
    {
        String cnp = citesteString("CNP client: ");
        Client client;
        try
        {
            client = clientService.getClientByCnp(cnp);
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
            return;
        }
        System.out.println("  Servicii disponibile: INTERNET_BANKING, SMS_ALERT, CARD_VIRTUAL, ASIGURARE_CARD");
        String tipStr = citesteString("Tip serviciu: ").toUpperCase();
        try
        {
            TipServiciu tip = TipServiciu.valueOf(tipStr);
            serviciuBancarService.aplicaPentruServiciu(client, tip);
            System.out.println("[OK] Serviciu activat pentru " + client.getPrenume() + " " + client.getNume() + ".");
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("[!] Tip necunoscut: " + tipStr);
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void dezactiveazaServiciu()
    {
        String cnp = citesteString("CNP client: ");
        Client client;
        try
        {
            client = clientService.getClientByCnp(cnp);
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
            return;
        }
        String numeServiciu = citesteString("Nume serviciu: ");
        try
        {
            serviciuBancarService.dezactiveazaServiciu(client, numeServiciu);
            System.out.println("[OK] Serviciu dezactivat.");
        }
        catch (Exception e)
        {
            System.out.println("[!] Eroare: " + e.getMessage());
        }
    }

    private static void afiseazaServiciiDisponibile()
    {
        System.out.println("--- Servicii disponibile (sortate alfabetic) ---");
        for (ServiciuBancar s : serviciuBancarService.getServiciiDisponibile().values())
        {
            System.out.printf("  %-20s | tip: %-20s | cost: %.2f RON/luna%n",
                    s.getNume(), s.getTip(), s.getCost());
        }
    }

    private static void serviciiClient()
    {
        String cnp = citesteString("CNP client: ");
        try
        {
            Client c = clientService.getClientByCnp(cnp);
            List<ServiciuBancar> servicii = c.getServicii();
            if (servicii.isEmpty())
            {
                System.out.println("  (clientul nu are servicii activate)");
                return;
            }
            System.out.println("--- Servicii " + c.getPrenume() + " " + c.getNume() + " ---");
            for (ServiciuBancar s : servicii)
            {
                System.out.printf("  %-20s | activ: %-5s | cost: %.2f RON%n",
                        s.getNume(), s.isActiv() ? "DA" : "NU", s.getCost());
            }
        }
        catch (Exception e)
        {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private static String citesteString(String prompt)
    {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int citesteInt(String prompt)
    {
        while (true)
        {
            System.out.print(prompt);
            String linie = scanner.nextLine().trim();
            try
            {
                return Integer.parseInt(linie);
            }
            catch (NumberFormatException e)
            {
                System.out.println("[!] Introduceti un numar intreg valid.");
            }
        }
    }

    private static double citesteDouble(String prompt)
    {
        while (true)
        {
            System.out.print(prompt);
            String linie = scanner.nextLine().trim();
            try
            {
                return Double.parseDouble(linie.replace(",", "."));
            }
            catch (NumberFormatException e)
            {
                System.out.println("[!] Introduceti un numar valid (ex: 100.50).");
            }
        }
    }

    private static LocalDate citesteData(String prompt)
    {
        System.out.print(prompt);
        String linie = scanner.nextLine().trim();
        try
        {
            return LocalDate.parse(linie, DATE_FORMAT);
        }
        catch (DateTimeParseException e)
        {
            System.out.println("[!] Format data invalid. Folositi dd-MM-yyyy.");
            return null;
        }
    }
}
