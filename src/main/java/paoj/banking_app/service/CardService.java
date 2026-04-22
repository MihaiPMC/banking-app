package paoj.banking_app.service;

import org.springframework.stereotype.Service;
import paoj.banking_app.enums.StatusCard;
import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.*;
import paoj.banking_app.model.ContCredit;
import paoj.banking_app.model.ContCurent;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class CardService
{
    private Map<String, Card> carduri;
    private ContService contService;
    private TranzactieService tranzactieService;

    public CardService(ContService contService, TranzactieService tranzactieService)
    {
        this.contService = contService;
        this.tranzactieService = tranzactieService;
        this.carduri = new HashMap<>();
    }

    public Card emiteCard(String iban, String tipCard)
    {
        Cont cont = contService.getConturi().get(iban);
        if (cont == null)
        {
            throw new IllegalStateException("Nu exista cont cu IBAN-ul: " + iban);
        }
        String numarCard = genereazaNumarCard();
        String cvv = genereazaCvv();
        LocalDate dataExpirare = LocalDate.now().plusYears(3);
        Card card;
        if ("DEBIT".equalsIgnoreCase(tipCard))
        {
            if (!(cont instanceof ContCurent))
            {
                throw new IllegalArgumentException("Un card de debit poate fi asociat doar unui cont curent.");
            }
            card = new CardDebit(numarCard, cvv, dataExpirare, StatusCard.ACTIV, cont);
        }
        else if ("CREDIT".equalsIgnoreCase(tipCard))
        {
            if (!(cont instanceof ContCredit))
            {
                throw new IllegalArgumentException("Un card de credit poate fi asociat doar unui cont de credit.");
            }
            card = new CardCredit(numarCard, cvv, dataExpirare, StatusCard.ACTIV, cont, 3000);
        }
        else
        {
            throw new IllegalArgumentException("Tip card necunoscut: " + tipCard + ". Valori acceptate: DEBIT, CREDIT.");
        }
        carduri.put(numarCard, card);
        return card;
    }

    public void blocheazaCard(String numarCard)
    {
        Card card = getCard(numarCard);
        if (card.getStatus() == StatusCard.BLOCAT)
        {
            throw new IllegalStateException("Cardul este deja blocat.");
        }
        card.setStatus(StatusCard.BLOCAT);
    }

    public void deblocheazaCard(String numarCard)
    {
        Card card = getCard(numarCard);
        if (card.getStatus() == StatusCard.EXPIRAT)
        {
            throw new IllegalStateException("Cardul expirat nu poate fi deblocat.");
        }
        card.setStatus(StatusCard.ACTIV);
    }

    public void platesteCuCardul(String numarCard, double suma, String descriere)
    {
        Card card = getCard(numarCard);
        if (card.getStatus() != StatusCard.ACTIV)
        {
            throw new IllegalStateException("Cardul nu este activ. Status curent: " + card.getStatus());
        }
        if (card instanceof CardCredit cardCredit)
        {
            ContCredit contCredit = (ContCredit) cardCredit.getContAsociat();
            if (contCredit.getSold() - suma < -cardCredit.getLimitaCard())
            {
                throw new IllegalStateException(
                        "Limita cardului de " + cardCredit.getLimitaCard() + " " + contCredit.getMoneda() + " ar fi depasita.");
            }
        }
        Cont cont = card.getContAsociat();
        cont.retrage(suma);
        Tranzactie t = new Tranzactie(suma, LocalDateTime.now(), TipTranzactie.PLATA_CARD, cont, null, descriere);
        tranzactieService.adaugaTranzactie(t);
    }

    private Card getCard(String numarCard)
    {
        Card card = carduri.get(numarCard);
        if (card == null)
        {
            throw new IllegalStateException("Nu exista card cu numarul: " + numarCard);
        }
        return card;
    }

    private String genereazaNumarCard()
    {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++)
        {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String genereazaCvv()
    {
        Random random = new Random();
        return String.format("%03d", random.nextInt(1000));
    }

    public Map<String, Card> getCarduri()
    {
        return carduri;
    }
}
