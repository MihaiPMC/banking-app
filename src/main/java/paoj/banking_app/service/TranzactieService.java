package paoj.banking_app.service;

import org.springframework.stereotype.Service;
import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.Tranzactie;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

@Service
public class TranzactieService
{
    private TreeSet<Tranzactie> tranzactii;

    public TranzactieService()
    {
        this.tranzactii = new TreeSet<>();
    }

    public void adaugaTranzactie(Tranzactie t)
    {
        if (t == null)
        {
            throw new IllegalArgumentException("Tranzactia nu poate fi null.");
        }
        tranzactii.add(t);
    }

    public List<Tranzactie> getTranzactiiPerioada(String iban, LocalDate start, LocalDate end)
    {
        if (start.isAfter(end))
        {
            throw new IllegalArgumentException("Data de start nu poate fi dupa data de sfarsit.");
        }
        List<Tranzactie> rezultat = new ArrayList<>();
        for (Tranzactie t : tranzactii)
        {
            LocalDate dataTranzactie = t.getDataOra().toLocalDate();
            boolean intervalValid = !dataTranzactie.isBefore(start) && !dataTranzactie.isAfter(end);
            boolean ibanPotrivit = t.getContSursa().getIban().equals(iban)
                    || (t.getContDestinatie() != null && t.getContDestinatie().getIban().equals(iban));
            if (intervalValid && ibanPotrivit)
            {
                rezultat.add(t);
            }
        }
        return rezultat;
    }

    public List<Tranzactie> cautaDupaSuma(double min, double max)
    {
        if (min < 0)
        {
            throw new IllegalArgumentException("Suma minima nu poate fi negativa.");
        }
        if (min > max)
        {
            throw new IllegalArgumentException("Suma minima nu poate fi mai mare decat suma maxima.");
        }
        List<Tranzactie> rezultat = new ArrayList<>();
        for (Tranzactie t : tranzactii)
        {
            if (t.getSuma() >= min && t.getSuma() <= max)
            {
                rezultat.add(t);
            }
        }
        return rezultat;
    }

    public List<Tranzactie> getTranzactiiDupaTip(TipTranzactie tip)
    {
        if (tip == null)
        {
            throw new IllegalArgumentException("Tipul tranzactiei nu poate fi null.");
        }
        List<Tranzactie> rezultat = new ArrayList<>();
        for (Tranzactie t : tranzactii)
        {
            if (t.getTip() == tip)
            {
                rezultat.add(t);
            }
        }
        return rezultat;
    }

    public TreeSet<Tranzactie> getTranzactii()
    {
        return tranzactii;
    }
}
