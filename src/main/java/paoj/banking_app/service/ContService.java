package paoj.banking_app.service;

import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.*;
import paoj.banking_app.repository.ClientRepository;
import paoj.banking_app.repository.ContRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ContService
{
    private Map<String, Cont> conturi;
    private TranzactieService tranzactieService;
    private ClientRepository clientRepository;
    private ContRepository contRepository;
    private AuditService auditService;

    public ContService(TranzactieService tranzactieService)
    {
        this.tranzactieService = tranzactieService;
        this.conturi = new HashMap<>();
        this.clientRepository = ClientRepository.getInstance();
        this.contRepository = ContRepository.getInstance();
        this.auditService = AuditService.getInstance();
    }

    public Cont deschideCont(Client titular, String tip, String moneda)
    {
        if (titular == null)
        {
            throw new IllegalArgumentException("Titularul nu poate fi null.");
        }
        String iban = genereazaIban();
        LocalDate azi = LocalDate.now();
        Cont cont;
        if ("CURENT".equalsIgnoreCase(tip))
        {
            cont = new ContCurent(iban, 0, moneda, titular, azi, 5.0);
        }
        else if ("ECONOMII".equalsIgnoreCase(tip))
        {
            cont = new ContEconomii(iban, 0, moneda, titular, azi, 3.5);
        }
        else if ("CREDIT".equalsIgnoreCase(tip))
        {
            cont = new ContCredit(iban, 0, moneda, titular, azi, 5000, 15.0);
        }
        else
        {
            throw new IllegalArgumentException("Tip de cont necunoscut: " + tip + ". Valori acceptate: CURENT, ECONOMII, CREDIT.");
        }
        conturi.put(iban, cont);
        titular.adaugaCont(cont);
        clientRepository.create(titular);
        contRepository.create(cont);
        auditService.log("deschide_cont");
        return cont;
    }

    public void depune(String iban, double suma)
    {
        Cont cont = getCont(iban);
        cont.depune(suma);
        contRepository.update(cont);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.DEPUNERE, cont, null, "Depunere numerar");
        tranzactieService.adaugaTranzactie(t);
        auditService.log("depune");
    }

    public void retrage(String iban, double suma)
    {
        Cont cont = getCont(iban);
        cont.retrage(suma);
        contRepository.update(cont);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Retragere numerar");
        tranzactieService.adaugaTranzactie(t);
        auditService.log("retrage");
    }

    public void transfer(String ibanSursa, String ibanDest, double suma)
    {
        if (ibanSursa.equals(ibanDest))
        {
            throw new IllegalArgumentException("IBAN-ul sursa si destinatie nu pot fi identice.");
        }
        Cont sursa = getCont(ibanSursa);
        Cont dest = getCont(ibanDest);
        sursa.retrage(suma);
        dest.depune(suma);
        contRepository.update(sursa);
        contRepository.update(dest);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.TRANSFER, sursa, dest, "Transfer interbancar");
        tranzactieService.adaugaTranzactie(t);
        auditService.log("transfer");
    }

    public ExtrasDeCont getExtras(String iban, LocalDate start, LocalDate end)
    {
        Cont cont = getCont(iban);
        List<Tranzactie> tranzactiiCont = tranzactieService.getTranzactiiPerioada(iban, start, end);
        double soldFinal = calculeazaSoldLaFinalulPerioadei(cont, end);
        double soldInitial = soldFinal;
        for (Tranzactie t : tranzactiiCont)
        {
            soldInitial = anuleazaEfectTranzactie(soldInitial, iban, t);
        }
        auditService.log("extras_cont");
        return new ExtrasDeCont(cont, start, end, tranzactiiCont, soldInitial, soldFinal);
    }

    private double calculeazaSoldLaFinalulPerioadei(Cont cont, LocalDate end)
    {
        double sold = cont.getSold();
        String iban = cont.getIban();
        for (Tranzactie tranzactie : tranzactieService.getTranzactii())
        {
            LocalDate dataTranzactie = tranzactie.getDataOra().toLocalDate();
            if (dataTranzactie.isAfter(end))
            {
                sold = anuleazaEfectTranzactie(sold, iban, tranzactie);
            }
        }
        return sold;
    }

    private double anuleazaEfectTranzactie(double sold, String iban, Tranzactie tranzactie)
    {
        boolean esteSursa = tranzactie.getContSursa().getIban().equals(iban);
        boolean esteDestinatie = tranzactie.getContDestinatie() != null
                && tranzactie.getContDestinatie().getIban().equals(iban);

        if (tranzactie.getTip() == TipTranzactie.DEPUNERE && esteSursa)
        {
            return sold - tranzactie.getSuma();
        }
        if ((tranzactie.getTip() == TipTranzactie.RETRAGERE || tranzactie.getTip() == TipTranzactie.PLATA_CARD) && esteSursa)
        {
            return sold + tranzactie.getSuma();
        }
        if (tranzactie.getTip() == TipTranzactie.TRANSFER)
        {
            if (esteSursa)
            {
                return sold + tranzactie.getSuma();
            }
            if (esteDestinatie)
            {
                return sold - tranzactie.getSuma();
            }
        }
        return sold;
    }

    public void calculeazaDobanzi()
    {
        for (Cont cont : conturi.values())
        {
            if (cont instanceof ContEconomii)
            {
                ((ContEconomii) cont).aplicaDobanda();
                contRepository.update(cont);
            }
        }
        auditService.log("calculeaza_dobanzi");
    }

    public void calculeazaDobanziLunare()
    {
        for (Cont cont : conturi.values())
        {
            if (cont instanceof ContEconomii contEconomii)
            {
                double dobanda = contEconomii.calculeazaDobandaLunara();
                contEconomii.aplicaDobandaLunara();
                contRepository.update(cont);
                Tranzactie t = new Tranzactie(dobanda, LocalDateTime.now(), TipTranzactie.DEPUNERE, cont, null, "Dobanda lunara aplicata");
                tranzactieService.adaugaTranzactie(t);
            }
        }
        auditService.log("calculeaza_dobanzi_lunare");
    }

    public void calculeazaDobanziCredit()
    {
        for (Cont cont : conturi.values())
        {
            if (cont instanceof ContCredit contCredit)
            {
                double dobanda = contCredit.calculeazaDobandaLunara();
                if (dobanda > 0)
                {
                    contCredit.aplicaDobandaLunara();
                    contRepository.update(cont);
                    Tranzactie t = new Tranzactie(dobanda, LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Dobanda lunara credit aplicata");
                    tranzactieService.adaugaTranzactie(t);
                }
            }
        }
        auditService.log("calculeaza_dobanzi_credit");
    }

    public void incaseazaTaxeServicii(Client client, String iban)
    {
        if (client == null)
        {
            throw new IllegalArgumentException("Clientul nu poate fi null.");
        }
        Cont cont = getCont(iban);
        for (paoj.banking_app.model.ServiciuBancar serviciu : client.getServicii())
        {
            if (serviciu.isActiv() && serviciu.getCost() > 0)
            {
                cont.retrage(serviciu.getCost());
                contRepository.update(cont);
                Tranzactie t = new Tranzactie(serviciu.getCost(), LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Taxa serviciu: " + serviciu.getNume());
                tranzactieService.adaugaTranzactie(t);
            }
        }
        auditService.log("incaseaza_taxe_servicii");
    }

    private Cont getCont(String iban)
    {
        Cont cont = conturi.get(iban);
        if (cont == null)
        {
            throw new IllegalStateException("Nu exista cont cu IBAN-ul: " + iban);
        }
        return cont;
    }

    private String genereazaIban()
    {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("RO");
        for (int i = 0; i < 22; i++)
        {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public Map<String, Cont> getConturi()
    {
        auditService.log("listeaza_conturi");
        return conturi;
    }

    public List<Cont> citesteConturiDinBazaDeDate()
    {
        auditService.log("citeste_conturi");
        return contRepository.readAll();
    }

    public Map<String, Double> getSoldTotalPeClientDinBazaDeDate()
    {
        auditService.log("raport_sold_total_clienti");
        return contRepository.readSoldTotalPeClient();
    }

    public List<Cont> cautaConturiCuSoldPesteDinBazaDeDate(double soldMinim)
    {
        auditService.log("cauta_conturi_cu_sold_peste");
        return contRepository.readConturiCuSoldPeste(soldMinim);
    }

    public List<RaportClientBancar> getRaportClientiCuConturiSiCarduriDinBazaDeDate()
    {
        auditService.log("raport_clienti_conturi_carduri");
        return contRepository.readRaportClientiCuConturiSiCarduri();
    }

    public void actualizeazaCont(Cont cont)
    {
        contRepository.update(cont);
        auditService.log("actualizeaza_cont");
    }

    public void stergeCont(String iban)
    {
        contRepository.delete(iban);
        conturi.remove(iban);
        auditService.log("sterge_cont");
    }
}
