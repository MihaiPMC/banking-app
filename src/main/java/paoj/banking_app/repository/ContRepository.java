package paoj.banking_app.repository;

import paoj.banking_app.database.DatabaseConnection;
import paoj.banking_app.model.Client;
import paoj.banking_app.model.Cont;
import paoj.banking_app.model.ContCredit;
import paoj.banking_app.model.ContCurent;
import paoj.banking_app.model.ContEconomii;
import paoj.banking_app.model.RaportClientBancar;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;

public class ContRepository implements CrudRepository<Cont, String>
{
    private static ContRepository instance;
    private final ClientRepository clientRepository;

    private ContRepository()
    {
        this.clientRepository = ClientRepository.getInstance();
    }

    public static ContRepository getInstance()
    {
        if (instance == null)
        {
            instance = new ContRepository();
        }
        return instance;
    }

    @Override
    public void create(Cont cont)
    {
        String sql = """
                INSERT INTO accounts (iban, tip, sold, moneda, titular_cnp, data_deschidere, comision_lunar, dobanda_anuala, limita_credit, dobanda_credit)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (iban) DO UPDATE SET
                    tip = EXCLUDED.tip,
                    sold = EXCLUDED.sold,
                    moneda = EXCLUDED.moneda,
                    titular_cnp = EXCLUDED.titular_cnp,
                    data_deschidere = EXCLUDED.data_deschidere,
                    comision_lunar = EXCLUDED.comision_lunar,
                    dobanda_anuala = EXCLUDED.dobanda_anuala,
                    limita_credit = EXCLUDED.limita_credit,
                    dobanda_credit = EXCLUDED.dobanda_credit
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            fillStatement(statement, cont);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot salva contul.", e);
        }
    }

    @Override
    public Optional<Cont> read(String iban)
    {
        String sql = "SELECT * FROM accounts WHERE iban = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, iban);
            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return Optional.of(mapCont(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi contul.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Cont> readAll()
    {
        String sql = "SELECT * FROM accounts ORDER BY data_deschidere, iban";
        List<Cont> conturi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                conturi.add(mapCont(result));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi conturile.", e);
        }
        return conturi;
    }

    public Map<String, Double> readSoldTotalPeClient()
    {
        String sql = """
                SELECT c.prenume, c.nume, COALESCE(SUM(a.sold), 0) AS sold_total
                FROM clients c
                LEFT JOIN accounts a ON a.titular_cnp = c.cnp
                GROUP BY c.cnp, c.prenume, c.nume
                ORDER BY sold_total DESC
                """;
        Map<String, Double> rezultat = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                String client = result.getString("prenume") + " " + result.getString("nume");
                rezultat.put(client, result.getDouble("sold_total"));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot calcula soldurile clientilor.", e);
        }
        return rezultat;
    }

    public List<Cont> readConturiCuSoldPeste(double soldMinim)
    {
        String sql = "SELECT * FROM accounts WHERE sold >= ? ORDER BY sold DESC";
        List<Cont> conturi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setDouble(1, soldMinim);
            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    conturi.add(mapCont(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot cauta conturile dupa sold.", e);
        }
        return conturi;
    }

    public List<RaportClientBancar> readRaportClientiCuConturiSiCarduri()
    {
        String sql = """
                SELECT c.prenume,
                       c.nume,
                       COUNT(DISTINCT a.iban) AS numar_conturi,
                       COUNT(DISTINCT carduri.numar_card) AS numar_carduri,
                       COALESCE((
                           SELECT SUM(a2.sold)
                           FROM accounts a2
                           WHERE a2.titular_cnp = c.cnp
                       ), 0) AS sold_total
                FROM clients c
                LEFT JOIN accounts a ON a.titular_cnp = c.cnp
                LEFT JOIN cards carduri ON carduri.iban = a.iban
                GROUP BY c.cnp, c.prenume, c.nume
                ORDER BY sold_total DESC, c.nume, c.prenume
                """;
        List<RaportClientBancar> rapoarte = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                String client = result.getString("prenume") + " " + result.getString("nume");
                rapoarte.add(new RaportClientBancar(
                        client,
                        result.getLong("numar_conturi"),
                        result.getLong("numar_carduri"),
                        result.getDouble("sold_total")
                ));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot genera raportul clientilor.", e);
        }
        return rapoarte;
    }

    @Override
    public void update(Cont cont)
    {
        create(cont);
    }

    @Override
    public void delete(String iban)
    {
        String sql = "DELETE FROM accounts WHERE iban = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, iban);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot sterge contul.", e);
        }
    }

    private void fillStatement(PreparedStatement statement, Cont cont) throws SQLException
    {
        statement.setString(1, cont.getIban());
        statement.setString(2, getTip(cont));
        statement.setDouble(3, cont.getSold());
        statement.setString(4, cont.getMoneda());
        statement.setString(5, cont.getTitular().getCnp());
        statement.setDate(6, Date.valueOf(cont.getDataDeschidere()));
        setTypeValues(statement, cont);
    }

    private void setTypeValues(PreparedStatement statement, Cont cont) throws SQLException
    {
        statement.setObject(7, null);
        statement.setObject(8, null);
        statement.setObject(9, null);
        statement.setObject(10, null);
        if (cont instanceof ContCurent contCurent)
        {
            statement.setDouble(7, contCurent.getComisionLunar());
        }
        else if (cont instanceof ContEconomii contEconomii)
        {
            statement.setDouble(8, contEconomii.getDobandaAnuala());
        }
        else if (cont instanceof ContCredit contCredit)
        {
            statement.setDouble(9, contCredit.getLimitaCredit());
            statement.setDouble(10, contCredit.getDobandaCredit());
        }
    }

    private String getTip(Cont cont)
    {
        if (cont instanceof ContCurent)
        {
            return "CURENT";
        }
        if (cont instanceof ContEconomii)
        {
            return "ECONOMII";
        }
        if (cont instanceof ContCredit)
        {
            return "CREDIT";
        }
        throw new IllegalArgumentException("Tip de cont necunoscut.");
    }

    private Cont mapCont(ResultSet result) throws SQLException
    {
        String titularCnp = result.getString("titular_cnp");
        Client titular = clientRepository.read(titularCnp)
                .orElseThrow(() -> new IllegalStateException("Client lipsa pentru CNP: " + titularCnp));
        String tip = result.getString("tip");
        Cont cont;
        if ("CURENT".equals(tip))
        {
            cont = new ContCurent(result.getString("iban"), result.getDouble("sold"), result.getString("moneda"), titular, result.getDate("data_deschidere").toLocalDate(), result.getDouble("comision_lunar"));
        }
        else if ("ECONOMII".equals(tip))
        {
            cont = new ContEconomii(result.getString("iban"), result.getDouble("sold"), result.getString("moneda"), titular, result.getDate("data_deschidere").toLocalDate(), result.getDouble("dobanda_anuala"));
        }
        else if ("CREDIT".equals(tip))
        {
            cont = new ContCredit(result.getString("iban"), result.getDouble("sold"), result.getString("moneda"), titular, result.getDate("data_deschidere").toLocalDate(), result.getDouble("limita_credit"), result.getDouble("dobanda_credit"));
        }
        else
        {
            throw new IllegalStateException("Tip de cont necunoscut: " + tip);
        }
        titular.adaugaCont(cont);
        return cont;
    }
}
