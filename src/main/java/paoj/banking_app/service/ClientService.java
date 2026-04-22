package paoj.banking_app.service;

import org.springframework.stereotype.Service;
import paoj.banking_app.model.Client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ClientService
{
    private List<Client> clienti;

    public ClientService()
    {
        this.clienti = new ArrayList<>();
    }

    public void adaugaClient(Client c)
    {
        if (c == null)
        {
            throw new IllegalArgumentException("Clientul nu poate fi null.");
        }
        for (Client existent : clienti)
        {
            if (existent.getCnp().equals(c.getCnp()))
            {
                throw new IllegalStateException("Exista deja un client cu CNP-ul: " + c.getCnp());
            }
        }
        clienti.add(c);
    }

    public Client getClientByCnp(String cnp)
    {
        for (Client c : clienti)
        {
            if (c.getCnp().equals(cnp))
            {
                return c;
            }
        }
        throw new IllegalStateException("Nu exista client cu CNP-ul: " + cnp);
    }

    public List<Client> getClientiSortatiDupaSold()
    {
        List<Client> sortat = new ArrayList<>(clienti);
        sortat.sort(Comparator.comparingDouble(Client::getSoldTotal).reversed());
        return sortat;
    }

    public List<Client> getClienti()
    {
        return clienti;
    }
}
