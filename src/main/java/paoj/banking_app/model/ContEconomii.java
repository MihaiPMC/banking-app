package paoj.banking_app.model;

import java.time.LocalDate;

public class ContEconomii extends Cont
{
    private double dobandaAnuala;

    public ContEconomii(String iban, double sold, String moneda, Client titular, LocalDate dataDeschidere, double dobandaAnuala)
    {
        super(iban, sold, moneda, titular, dataDeschidere);
        this.dobandaAnuala = dobandaAnuala;
    }

    @Override
    public double calculeazaComision()
    {
        return 0;
    }

    public double calculeazaDobanda()
    {
        return sold * dobandaAnuala / 100;
    }

    public double calculeazaDobandaLunara()
    {
        return sold * dobandaAnuala / 100 / 12;
    }

    public void aplicaDobanda()
    {
        sold += calculeazaDobanda();
    }

    public void aplicaDobandaLunara()
    {
        sold += calculeazaDobandaLunara();
    }

    public double getDobandaAnuala()
    {
        return dobandaAnuala;
    }

    public void setDobandaAnuala(double dobandaAnuala)
    {
        this.dobandaAnuala = dobandaAnuala;
    }

    @Override
    public String toString()
    {
        return "ContEconomii{iban='" + iban + "', sold=" + sold + " " + moneda + ", dobandaAnuala=" + dobandaAnuala + "%}";
    }
}
