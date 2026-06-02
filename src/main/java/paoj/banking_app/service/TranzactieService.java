package paoj.banking_app.service;

import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.RaportTranzactieClient;
import paoj.banking_app.model.Tranzactie;
import paoj.banking_app.repository.TranzactieRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

public class TranzactieService
{
    private TreeSet<Tranzactie> tranzactii;
    private TranzactieRepository tranzactieRepository;
    private AuditService auditService;

    public TranzactieService()
    {
        this.tranzactii = new TreeSet<>();
        this.tranzactieRepository = TranzactieRepository.getInstance();
        this.auditService = AuditService.getInstance();
    }

    public void adaugaTranzactie(Tranzactie t)
    {
        if (t == null)
        {
            throw new IllegalArgumentException("Tranzactia nu poate fi null.");
        }
        tranzactii.add(t);
        tranzactieRepository.create(t);
        auditService.log("adauga_tranzactie");
    }

    public List<Tranzactie> getTranzactiiPerioada(String iban, LocalDate start, LocalDate end)
    {
        if (start.isAfter(end))
        {
            throw new IllegalArgumentException("Data de start nu poate fi dupa data de sfarsit.");
        }
        auditService.log("cauta_tranzactii_perioada");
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
        auditService.log("cauta_tranzactii_suma");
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
        auditService.log("cauta_tranzactii_tip");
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
        auditService.log("listeaza_tranzactii");
        return tranzactii;
    }

    public Optional<Tranzactie> citesteTranzactieDinBazaDeDate(String id)
    {
        auditService.log("citeste_tranzactie");
        return tranzactieRepository.read(id);
    }

    public List<Tranzactie> citesteToateTranzactiileDinBazaDeDate()
    {
        auditService.log("citeste_tranzactii");
        return tranzactieRepository.readAll();
    }

    public Map<TipTranzactie, Double> getVolumTranzactiiPeTipDinBazaDeDate()
    {
        auditService.log("raport_volum_tranzactii_tip");
        return tranzactieRepository.readVolumPeTip();
    }

    public List<Tranzactie> cautaTranzactiiMariDinBazaDeDate(double sumaMinima)
    {
        auditService.log("cauta_tranzactii_mari");
        return tranzactieRepository.readTranzactiiMari(sumaMinima);
    }

    public List<RaportTranzactieClient> getRaportTranzactiiCuClientiDinBazaDeDate(double sumaMinima)
    {
        auditService.log("raport_tranzactii_clienti");
        return tranzactieRepository.readTranzactiiCuClienti(sumaMinima);
    }

    public void actualizeazaTranzactie(Tranzactie tranzactie)
    {
        tranzactieRepository.update(tranzactie);
        auditService.log("actualizeaza_tranzactie");
    }

    public void stergeTranzactie(String id)
    {
        tranzactieRepository.delete(id);
        tranzactii.removeIf(tranzactie -> tranzactie.getId().equals(id));
        auditService.log("sterge_tranzactie");
    }
}
