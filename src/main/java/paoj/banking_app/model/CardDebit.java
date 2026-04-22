package paoj.banking_app.model;

import paoj.banking_app.enums.StatusCard;

import java.time.LocalDate;

public class CardDebit extends Card
{
    public CardDebit(String numarCard, String cvv, LocalDate dataExpirare, StatusCard status, Cont contAsociat)
    {
        super(numarCard, cvv, dataExpirare, status, contAsociat);
    }

    @Override
    public String toString()
    {
        return "CardDebit{numarCard='" + numarCard + "', status=" + status + ", cont=" + contAsociat.getIban() + ", expira=" + dataExpirare + "}";
    }
}
