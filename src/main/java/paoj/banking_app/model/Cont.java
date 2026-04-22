package paoj.banking_app.model;

import java.time.LocalDate;
import java.util.Objects;

public abstract class Cont
{
    protected String iban;
    protected double sold;
    protected String moneda;
    protected Client titular;
    protected LocalDate dataDeschidere;

    public Cont(String iban, double sold, String moneda, Client titular, LocalDate dataDeschidere)
    {
        this.iban = iban;
        this.sold = sold;
        this.moneda = moneda;
        this.titular = titular;
        this.dataDeschidere = dataDeschidere;
    }

    public void depune(double suma)
    {
        if (suma <= 0)
        {
            throw new IllegalArgumentException("Suma de depus trebuie sa fie pozitiva.");
        }
        sold += suma;
    }

    public void retrage(double suma)
    {
        if (suma <= 0)
        {
            throw new IllegalArgumentException("Suma de retras trebuie sa fie pozitiva.");
        }
        if (suma > sold)
        {
            throw new IllegalStateException("Fonduri insuficiente pentru retragere de " + suma + " " + moneda + ".");
        }
        sold -= suma;
    }

    public abstract double calculeazaComision();

    public String getIban()
    {
        return iban;
    }

    public void setIban(String iban)
    {
        this.iban = iban;
    }

    public double getSold()
    {
        return sold;
    }

    public void setSold(double sold)
    {
        this.sold = sold;
    }

    public String getMoneda()
    {
        return moneda;
    }

    public void setMoneda(String moneda)
    {
        this.moneda = moneda;
    }

    public Client getTitular()
    {
        return titular;
    }

    public void setTitular(Client titular)
    {
        this.titular = titular;
    }

    public LocalDate getDataDeschidere()
    {
        return dataDeschidere;
    }

    public void setDataDeschidere(LocalDate dataDeschidere)
    {
        this.dataDeschidere = dataDeschidere;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }
        if (!(o instanceof Cont))
        {
            return false;
        }
        Cont cont = (Cont) o;
        return Objects.equals(iban, cont.iban);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(iban);
    }

    @Override
    public String toString()
    {
        return getClass().getSimpleName() + "{iban='" + iban + "', sold=" + sold + " " + moneda + "}";
    }
}
