package paoj.banking_app.model;

import java.time.LocalDate;

public abstract class Persoana
{
    protected String cnp;
    protected String nume;
    protected String prenume;
    protected String email;
    protected String telefon;
    protected LocalDate dataNasterii;

    public Persoana(String cnp, String nume, String prenume, String email, String telefon, LocalDate dataNasterii)
    {
        this.cnp = cnp;
        this.nume = nume;
        this.prenume = prenume;
        this.email = email;
        this.telefon = telefon;
        this.dataNasterii = dataNasterii;
    }

    public abstract String getRol();

    public String getCnp()
    {
        return cnp;
    }

    public void setCnp(String cnp)
    {
        this.cnp = cnp;
    }

    public String getNume()
    {
        return nume;
    }

    public void setNume(String nume)
    {
        this.nume = nume;
    }

    public String getPrenume()
    {
        return prenume;
    }

    public void setPrenume(String prenume)
    {
        this.prenume = prenume;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getTelefon()
    {
        return telefon;
    }

    public void setTelefon(String telefon)
    {
        this.telefon = telefon;
    }

    public LocalDate getDataNasterii()
    {
        return dataNasterii;
    }

    public void setDataNasterii(LocalDate dataNasterii)
    {
        this.dataNasterii = dataNasterii;
    }

    @Override
    public String toString()
    {
        return getRol() + " [" + cnp + "] " + prenume + " " + nume + " <" + email + ">";
    }
}
