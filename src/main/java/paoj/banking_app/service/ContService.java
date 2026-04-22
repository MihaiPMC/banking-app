package paoj.banking_app.service;

import org.springframework.stereotype.Service;
import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class ContService
{
    private Map<String, Cont> conturi;
    private TranzactieService tranzactieService;

    public ContService(TranzactieService tranzactieService)
    {
        this.tranzactieService = tranzactieService;
        this.conturi = new HashMap<>();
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
        return cont;
    }

    public void depune(String iban, double suma)
    {
        Cont cont = getCont(iban);
        cont.depune(suma);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.DEPUNERE, cont, null, "Depunere numerar");
        tranzactieService.adaugaTranzactie(t);
    }

    public void retrage(String iban, double suma)
    {
        Cont cont = getCont(iban);
        cont.retrage(suma);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Retragere numerar");
        tranzactieService.adaugaTranzactie(t);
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
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.TRANSFER, sursa, dest, "Transfer interbancar");
        tranzactieService.adaugaTranzactie(t);
    }

    public ExtrasDeCont getExtras(String iban, LocalDate start, LocalDate end)
    {
        Cont cont = getCont(iban);
        List<Tranzactie> tranzactiiCont = tranzactieService.getTranzactiiPerioada(iban, start, end);
        double soldFinal = cont.getSold();
        double soldInitial = soldFinal;
        for (Tranzactie t : tranzactiiCont)
        {
            if (t.getTip() == TipTranzactie.DEPUNERE)
            {
                soldInitial -= t.getSuma();
            }
            else if (t.getTip() == TipTranzactie.RETRAGERE || t.getTip() == TipTranzactie.PLATA_CARD)
            {
                soldInitial += t.getSuma();
            }
            else if (t.getTip() == TipTranzactie.TRANSFER)
            {
                if (t.getContSursa().getIban().equals(iban))
                {
                    soldInitial += t.getSuma();
                }
                else
                {
                    soldInitial -= t.getSuma();
                }
            }
        }
        return new ExtrasDeCont(cont, start, end, tranzactiiCont, soldInitial, soldFinal);
    }

    public void calculeazaDobanzi()
    {
        for (Cont cont : conturi.values())
        {
            if (cont instanceof ContEconomii)
            {
                ((ContEconomii) cont).aplicaDobanda();
            }
        }
    }

    public void calculeazaDobanziLunare()
    {
        for (Cont cont : conturi.values())
        {
            if (cont instanceof ContEconomii contEconomii)
            {
                double dobanda = contEconomii.calculeazaDobandaLunara();
                contEconomii.aplicaDobandaLunara();
                Tranzactie t = new Tranzactie(dobanda, LocalDateTime.now(), TipTranzactie.DEPUNERE, cont, null, "Dobanda lunara aplicata");
                tranzactieService.adaugaTranzactie(t);
            }
        }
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
                    Tranzactie t = new Tranzactie(dobanda, LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Dobanda lunara credit aplicata");
                    tranzactieService.adaugaTranzactie(t);
                }
            }
        }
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
                Tranzactie t = new Tranzactie(serviciu.getCost(), LocalDateTime.now(), TipTranzactie.RETRAGERE, cont, null, "Taxa serviciu: " + serviciu.getNume());
                tranzactieService.adaugaTranzactie(t);
            }
        }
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
        return conturi;
    }
}
