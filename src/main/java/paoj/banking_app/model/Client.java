package paoj.banking_app.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Client extends Persoana
{
    private List<Cont> conturi;
    private List<ServiciuBancar> servicii;

    public Client(String cnp, String nume, String prenume, String email, String telefon, LocalDate dataNasterii)
    {
        super(cnp, nume, prenume, email, telefon, dataNasterii);
        this.conturi = new ArrayList<>();
        this.servicii = new ArrayList<>();
    }

    @Override
    public String getRol()
    {
        return "CLIENT";
    }

    public double getSoldTotal()
    {
        double total = 0;
        for (Cont cont : conturi)
        {
            total += cont.getSold();
        }
        return total;
    }

    public void adaugaCont(Cont cont)
    {
        conturi.add(cont);
    }

    public void adaugaServiciu(ServiciuBancar serviciu)
    {
        servicii.add(serviciu);
    }

    public List<Cont> getConturi()
    {
        return conturi;
    }

    public List<ServiciuBancar> getServicii()
    {
        return servicii;
    }

    @Override
    public String toString()
    {
        return "Client{cnp='" + cnp + "', nume='" + prenume + " " + nume + "', soldTotal=" + getSoldTotal() + " RON}";
    }
}
