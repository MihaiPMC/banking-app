package paoj.banking_app.service;

import paoj.banking_app.model.Client;
import paoj.banking_app.repository.ClientRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ClientService
{
    private List<Client> clienti;
    private ClientRepository clientRepository;
    private AuditService auditService;

    public ClientService()
    {
        this.clienti = new ArrayList<>();
        this.clientRepository = ClientRepository.getInstance();
        this.auditService = AuditService.getInstance();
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
        clientRepository.create(c);
        auditService.log("adauga_client");
    }

    public Client getClientByCnp(String cnp)
    {
        auditService.log("cauta_client_cnp");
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
        auditService.log("listeaza_clienti_sortati_dupa_sold");
        List<Client> sortat = new ArrayList<>(clienti);
        sortat.sort(Comparator.comparingDouble(Client::getSoldTotal).reversed());
        return sortat;
    }

    public List<Client> getClienti()
    {
        auditService.log("listeaza_clienti");
        return clienti;
    }

    public Optional<Client> citesteClientDinBazaDeDate(String cnp)
    {
        auditService.log("citeste_client");
        return clientRepository.read(cnp);
    }

    public List<Client> citesteTotiClientiiDinBazaDeDate()
    {
        auditService.log("citeste_clienti");
        return clientRepository.readAll();
    }

    public void actualizeazaClient(Client client)
    {
        clientRepository.update(client);
        auditService.log("actualizeaza_client");
    }

    public void stergeClient(String cnp)
    {
        clientRepository.delete(cnp);
        clienti.removeIf(client -> client.getCnp().equals(cnp));
        auditService.log("sterge_client");
    }
}
