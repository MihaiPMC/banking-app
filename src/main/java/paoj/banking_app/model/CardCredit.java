package paoj.banking_app.model;

import paoj.banking_app.enums.StatusCard;

import java.time.LocalDate;

public class CardCredit extends Card
{
    private double limitaCard;

    public CardCredit(String numarCard, String cvv, LocalDate dataExpirare, StatusCard status, Cont contAsociat, double limitaCard)
    {
        super(numarCard, cvv, dataExpirare, status, contAsociat);
        this.limitaCard = limitaCard;
    }

    public double getLimitaCard()
    {
        return limitaCard;
    }

    public void setLimitaCard(double limitaCard)
    {
        this.limitaCard = limitaCard;
    }

    public double getDobanda()
    {
        return ((ContCredit) contAsociat).getDobandaCredit();
    }

    @Override
    public String toString()
    {
        return "CardCredit{numarCard='" + numarCard + "', status=" + status
                + ", cont=" + contAsociat.getIban()
                + ", limitaCard=" + limitaCard + " RON"
                + ", dobanda=" + getDobanda() + "%, expira=" + dataExpirare + "}";
    }
}
