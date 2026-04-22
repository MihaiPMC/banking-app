package paoj.banking_app.model;

import java.time.LocalDate;

public class Angajat extends Persoana
{
    private String functie;
    private double salariu;

    public Angajat(String cnp, String nume, String prenume, String email, String telefon, LocalDate dataNasterii, String functie, double salariu)
    {
        super(cnp, nume, prenume, email, telefon, dataNasterii);
        this.functie = functie;
        this.salariu = salariu;
    }

    @Override
    public String getRol()
    {
        return "ANGAJAT";
    }

    public String getFunctie()
    {
        return functie;
    }

    public void setFunctie(String functie)
    {
        this.functie = functie;
    }

    public double getSalariu()
    {
        return salariu;
    }

    public void setSalariu(double salariu)
    {
        this.salariu = salariu;
    }

    @Override
    public String toString()
    {
        return "Angajat{cnp='" + cnp + "', nume='" + prenume + " " + nume + "', functie='" + functie + "', salariu=" + salariu + " RON}";
    }
}
