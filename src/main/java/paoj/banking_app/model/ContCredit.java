package paoj.banking_app.model;

import java.time.LocalDate;

public class ContCredit extends Cont
{
    private double limitaCredit;
    private double dobandaCredit;

    public ContCredit(String iban, double sold, String moneda, Client titular, LocalDate dataDeschidere, double limitaCredit, double dobandaCredit)
    {
        super(iban, sold, moneda, titular, dataDeschidere);
        this.limitaCredit = limitaCredit;
        this.dobandaCredit = dobandaCredit;
    }

    @Override
    public void retrage(double suma)
    {
        if (suma <= 0)
        {
            throw new IllegalArgumentException("Suma de retras trebuie sa fie pozitiva.");
        }
        if (sold - suma < -limitaCredit)
        {
            throw new IllegalStateException("Limita de credit de " + limitaCredit + " " + moneda + " ar fi depasita.");
        }
        sold -= suma;
    }

    public double calculeazaDobandaLunara()
    {
        if (sold >= 0)
        {
            return 0;
        }
        return Math.abs(sold) * dobandaCredit / 100 / 12;
    }

    public void aplicaDobandaLunara()
    {
        double dobanda = calculeazaDobandaLunara();
        if (dobanda > 0)
        {
            sold -= dobanda;
        }
    }

    @Override
    public double calculeazaComision()
    {
        return dobandaCredit;
    }

    public double getLimitaCredit()
    {
        return limitaCredit;
    }

    public void setLimitaCredit(double limitaCredit)
    {
        this.limitaCredit = limitaCredit;
    }

    public double getDobandaCredit()
    {
        return dobandaCredit;
    }

    public void setDobandaCredit(double dobandaCredit)
    {
        this.dobandaCredit = dobandaCredit;
    }

    @Override
    public String toString()
    {
        return "ContCredit{iban='" + iban + "', sold=" + sold + " " + moneda + ", limitaCredit=" + limitaCredit + ", dobandaCredit=" + dobandaCredit + "%}";
    }
}
