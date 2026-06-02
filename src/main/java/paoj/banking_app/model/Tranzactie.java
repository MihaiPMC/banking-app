package paoj.banking_app.model;

import paoj.banking_app.enums.TipTranzactie;

import java.time.LocalDateTime;
import java.util.UUID;

public class Tranzactie implements Comparable<Tranzactie>
{
    private String id;
    private double suma;
    private LocalDateTime dataOra;
    private TipTranzactie tip;
    private Cont contSursa;
    private Cont contDestinatie;
    private String descriere;

    public Tranzactie(double suma, LocalDateTime dataOra, TipTranzactie tip, Cont contSursa, Cont contDestinatie, String descriere)
    {
        this.id = UUID.randomUUID().toString();
        this.suma = suma;
        this.dataOra = dataOra;
        this.tip = tip;
        this.contSursa = contSursa;
        this.contDestinatie = contDestinatie;
        this.descriere = descriere;
    }

    @Override
    public int compareTo(Tranzactie other)
    {
        int cmp = other.dataOra.compareTo(this.dataOra);
        if (cmp != 0)
        {
            return cmp;
        }
        return this.id.compareTo(other.id);
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public double getSuma()
    {
        return suma;
    }

    public void setSuma(double suma)
    {
        this.suma = suma;
    }

    public LocalDateTime getDataOra()
    {
        return dataOra;
    }

    public void setDataOra(LocalDateTime dataOra)
    {
        this.dataOra = dataOra;
    }

    public TipTranzactie getTip()
    {
        return tip;
    }

    public void setTip(TipTranzactie tip)
    {
        this.tip = tip;
    }

    public Cont getContSursa()
    {
        return contSursa;
    }

    public void setContSursa(Cont contSursa)
    {
        this.contSursa = contSursa;
    }

    public Cont getContDestinatie()
    {
        return contDestinatie;
    }

    public void setContDestinatie(Cont contDestinatie)
    {
        this.contDestinatie = contDestinatie;
    }

    public String getDescriere()
    {
        return descriere;
    }

    public void setDescriere(String descriere)
    {
        this.descriere = descriere;
    }

    @Override
    public String toString()
    {
        String dest = contDestinatie != null ? " -> " + contDestinatie.getIban() : "";
        return "Tranzactie{id=" + id.substring(0, 8) + "..., tip=" + tip
                + ", suma=" + suma + ", dataOra=" + dataOra
                + ", sursa=" + contSursa.getIban() + dest
                + ", descriere='" + descriere + "'}";
    }
}
