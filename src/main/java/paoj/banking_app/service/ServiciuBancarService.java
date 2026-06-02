package paoj.banking_app.service;

import paoj.banking_app.enums.TipServiciu;
import paoj.banking_app.model.Client;
import paoj.banking_app.model.ServiciuBancar;

import java.util.TreeMap;

public class ServiciuBancarService
{
    private TreeMap<String, ServiciuBancar> serviciiDisponibile;
    private AuditService auditService;

    public ServiciuBancarService()
    {
        this.serviciiDisponibile = new TreeMap<>();
        this.auditService = AuditService.getInstance();
        initializeazaServicii();
    }

    private void initializeazaServicii()
    {
        serviciiDisponibile.put("Asigurare Card", new ServiciuBancar("Asigurare Card", TipServiciu.ASIGURARE_CARD, 15.0, true));
        serviciiDisponibile.put("Card Virtual", new ServiciuBancar("Card Virtual", TipServiciu.CARD_VIRTUAL, 0.0, true));
        serviciiDisponibile.put("Internet Banking", new ServiciuBancar("Internet Banking", TipServiciu.INTERNET_BANKING, 0.0, true));
        serviciiDisponibile.put("SMS Alert", new ServiciuBancar("SMS Alert", TipServiciu.SMS_ALERT, 2.0, true));
    }

    public void aplicaPentruServiciu(Client client, TipServiciu tip)
    {
        if (client == null)
        {
            throw new IllegalArgumentException("Clientul nu poate fi null.");
        }
        ServiciuBancar disponibil = null;
        for (ServiciuBancar s : serviciiDisponibile.values())
        {
            if (s.getTip() == tip)
            {
                disponibil = s;
                break;
            }
        }
        if (disponibil == null)
        {
            throw new IllegalStateException("Serviciul de tip " + tip + " nu este disponibil.");
        }
        for (ServiciuBancar s : client.getServicii())
        {
            if (s.getTip() == tip && s.isActiv())
            {
                throw new IllegalStateException("Clientul are deja serviciul activ: " + tip);
            }
        }
        ServiciuBancar serviciuNou = new ServiciuBancar(disponibil.getNume(), disponibil.getTip(), disponibil.getCost(), true);
        client.adaugaServiciu(serviciuNou);
        auditService.log("aplica_serviciu");
    }

    public void dezactiveazaServiciu(Client client, String numeServiciu)
    {
        if (client == null)
        {
            throw new IllegalArgumentException("Clientul nu poate fi null.");
        }
        for (ServiciuBancar s : client.getServicii())
        {
            if (s.getNume().equalsIgnoreCase(numeServiciu))
            {
                if (!s.isActiv())
                {
                    throw new IllegalStateException("Serviciul '" + numeServiciu + "' este deja inactiv.");
                }
                s.setActiv(false);
                auditService.log("dezactiveaza_serviciu");
                return;
            }
        }
        throw new IllegalStateException("Clientul nu are serviciul: " + numeServiciu);
    }

    public TreeMap<String, ServiciuBancar> getServiciiDisponibile()
    {
        auditService.log("citeste_servicii_disponibile");
        return serviciiDisponibile;
    }
}
