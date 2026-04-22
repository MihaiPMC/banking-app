package paoj.banking_app.model;

import paoj.banking_app.enums.StatusCard;

import java.time.LocalDate;

public abstract class Card
{
    protected String numarCard;
    protected String cvv;
    protected LocalDate dataExpirare;
    protected StatusCard status;
    protected Cont contAsociat;

    public Card(String numarCard, String cvv, LocalDate dataExpirare, StatusCard status, Cont contAsociat)
    {
        this.numarCard = numarCard;
        this.cvv = cvv;
        this.dataExpirare = dataExpirare;
        this.status = status;
        this.contAsociat = contAsociat;
    }

    public String getNumarCard()
    {
        return numarCard;
    }

    public void setNumarCard(String numarCard)
    {
        this.numarCard = numarCard;
    }

    public String getCvv()
    {
        return cvv;
    }

    public void setCvv(String cvv)
    {
        this.cvv = cvv;
    }

    public LocalDate getDataExpirare()
    {
        return dataExpirare;
    }

    public void setDataExpirare(LocalDate dataExpirare)
    {
        this.dataExpirare = dataExpirare;
    }

    public StatusCard getStatus()
    {
        return status;
    }

    public void setStatus(StatusCard status)
    {
        this.status = status;
    }

    public Cont getContAsociat()
    {
        return contAsociat;
    }

    public void setContAsociat(Cont contAsociat)
    {
        this.contAsociat = contAsociat;
    }

    @Override
    public String toString()
    {
        return getClass().getSimpleName() + "{numarCard='" + numarCard + "', status=" + status + ", cont=" + contAsociat.getIban() + ", expira=" + dataExpirare + "}";
    }
}
