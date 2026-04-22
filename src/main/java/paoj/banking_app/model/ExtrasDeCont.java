package paoj.banking_app.model;

import java.time.LocalDate;
import java.util.List;

public class ExtrasDeCont
{
    private Cont cont;
    private LocalDate dataStart;
    private LocalDate dataEnd;
    private List<Tranzactie> tranzactii;
    private double soldInitial;
    private double soldFinal;

    public ExtrasDeCont(Cont cont, LocalDate dataStart, LocalDate dataEnd, List<Tranzactie> tranzactii, double soldInitial, double soldFinal)
    {
        this.cont = cont;
        this.dataStart = dataStart;
        this.dataEnd = dataEnd;
        this.tranzactii = tranzactii;
        this.soldInitial = soldInitial;
        this.soldFinal = soldFinal;
    }

    public void afiseaza()
    {
        System.out.println("======================================");
        System.out.println("         EXTRAS DE CONT               ");
        System.out.println("======================================");
        System.out.println("IBAN    : " + cont.getIban());
        System.out.println("Titular : " + cont.getTitular().getPrenume() + " " + cont.getTitular().getNume());
        System.out.println("Moneda  : " + cont.getMoneda());
        System.out.println("Perioada: " + dataStart + " - " + dataEnd);
        System.out.println("--------------------------------------");
        System.out.printf("Sold initial: %10.2f %s%n", soldInitial, cont.getMoneda());
        System.out.println("--------------------------------------");
        if (tranzactii.isEmpty())
        {
            System.out.println("  (nicio tranzactie in aceasta perioada)");
        }
        else
        {
            for (Tranzactie t : tranzactii)
            {
                System.out.println("  " + t);
            }
        }
        System.out.println("--------------------------------------");
        System.out.printf("Sold final  : %10.2f %s%n", soldFinal, cont.getMoneda());
        System.out.println("======================================");
    }

    public Cont getCont()
    {
        return cont;
    }

    public LocalDate getDataStart()
    {
        return dataStart;
    }

    public LocalDate getDataEnd()
    {
        return dataEnd;
    }

    public List<Tranzactie> getTranzactii()
    {
        return tranzactii;
    }

    public double getSoldInitial()
    {
        return soldInitial;
    }

    public double getSoldFinal()
    {
        return soldFinal;
    }
}
