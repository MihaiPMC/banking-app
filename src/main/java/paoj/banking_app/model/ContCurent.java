package paoj.banking_app.model;

import java.time.LocalDate;

public class ContCurent extends Cont
{
    private double comisionLunar;

    public ContCurent(String iban, double sold, String moneda, Client titular, LocalDate dataDeschidere, double comisionLunar)
    {
        super(iban, sold, moneda, titular, dataDeschidere);
        this.comisionLunar = comisionLunar;
    }

    @Override
    public double calculeazaComision()
    {
        return comisionLunar;
    }

    public double getComisionLunar()
    {
        return comisionLunar;
    }

    public void setComisionLunar(double comisionLunar)
    {
        this.comisionLunar = comisionLunar;
    }

    @Override
    public String toString()
    {
        return "ContCurent{iban='" + iban + "', sold=" + sold + " " + moneda + ", comisionLunar=" + comisionLunar + " RON}";
    }
}
