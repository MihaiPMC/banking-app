package paoj.banking_app.repository;

import paoj.banking_app.database.DatabaseConnection;
import paoj.banking_app.enums.TipTranzactie;
import paoj.banking_app.model.Cont;
import paoj.banking_app.model.RaportTranzactieClient;
import paoj.banking_app.model.Tranzactie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;

public class TranzactieRepository implements CrudRepository<Tranzactie, String>
{
    private static TranzactieRepository instance;
    private final ContRepository contRepository;

    private TranzactieRepository()
    {
        this.contRepository = ContRepository.getInstance();
    }

    public static TranzactieRepository getInstance()
    {
        if (instance == null)
        {
            instance = new TranzactieRepository();
        }
        return instance;
    }

    @Override
    public void create(Tranzactie tranzactie)
    {
        String sql = """
                INSERT INTO bank_transactions (id, suma, data_ora, tip, cont_sursa_iban, cont_destinatie_iban, descriere)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    suma = EXCLUDED.suma,
                    data_ora = EXCLUDED.data_ora,
                    tip = EXCLUDED.tip,
                    cont_sursa_iban = EXCLUDED.cont_sursa_iban,
                    cont_destinatie_iban = EXCLUDED.cont_destinatie_iban,
                    descriere = EXCLUDED.descriere
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            fillStatement(statement, tranzactie);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot salva tranzactia.", e);
        }
    }

    @Override
    public Optional<Tranzactie> read(String id)
    {
        String sql = "SELECT * FROM bank_transactions WHERE id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return Optional.of(mapTranzactie(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi tranzactia.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Tranzactie> readAll()
    {
        String sql = "SELECT * FROM bank_transactions ORDER BY data_ora DESC";
        List<Tranzactie> tranzactii = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                tranzactii.add(mapTranzactie(result));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi tranzactiile.", e);
        }
        return tranzactii;
    }

    public Map<TipTranzactie, Double> readVolumPeTip()
    {
        String sql = """
                SELECT tip, SUM(suma) AS total
                FROM bank_transactions
                GROUP BY tip
                ORDER BY total DESC
                """;
        Map<TipTranzactie, Double> rezultat = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                rezultat.put(TipTranzactie.valueOf(result.getString("tip")), result.getDouble("total"));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot calcula volumul tranzactiilor.", e);
        }
        return rezultat;
    }

    public List<Tranzactie> readTranzactiiMari(double sumaMinima)
    {
        String sql = "SELECT * FROM bank_transactions WHERE suma >= ? ORDER BY suma DESC, data_ora DESC LIMIT 10";
        List<Tranzactie> tranzactii = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setDouble(1, sumaMinima);
            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    tranzactii.add(mapTranzactie(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot cauta tranzactiile mari.", e);
        }
        return tranzactii;
    }

    public List<RaportTranzactieClient> readTranzactiiCuClienti(double sumaMinima)
    {
        String sql = """
                SELECT t.tip,
                       t.suma,
                       t.data_ora,
                       t.cont_sursa_iban,
                       t.cont_destinatie_iban,
                       cs.prenume AS prenume_sursa,
                       cs.nume AS nume_sursa,
                       cd.prenume AS prenume_destinatie,
                       cd.nume AS nume_destinatie
                FROM bank_transactions t
                JOIN accounts cont_sursa ON cont_sursa.iban = t.cont_sursa_iban
                JOIN clients cs ON cs.cnp = cont_sursa.titular_cnp
                LEFT JOIN accounts cont_destinatie ON cont_destinatie.iban = t.cont_destinatie_iban
                LEFT JOIN clients cd ON cd.cnp = cont_destinatie.titular_cnp
                WHERE t.suma >= ?
                ORDER BY t.data_ora DESC
                LIMIT 10
                """;
        List<RaportTranzactieClient> rapoarte = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setDouble(1, sumaMinima);
            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    String clientSursa = result.getString("prenume_sursa") + " " + result.getString("nume_sursa");
                    String prenumeDestinatie = result.getString("prenume_destinatie");
                    String clientDestinatie = null;
                    if (prenumeDestinatie != null)
                    {
                        clientDestinatie = prenumeDestinatie + " " + result.getString("nume_destinatie");
                    }
                    rapoarte.add(new RaportTranzactieClient(
                            TipTranzactie.valueOf(result.getString("tip")),
                            result.getDouble("suma"),
                            result.getTimestamp("data_ora").toLocalDateTime(),
                            clientSursa,
                            result.getString("cont_sursa_iban"),
                            clientDestinatie,
                            result.getString("cont_destinatie_iban")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot genera raportul tranzactiilor cu clienti.", e);
        }
        return rapoarte;
    }

    @Override
    public void update(Tranzactie tranzactie)
    {
        create(tranzactie);
    }

    @Override
    public void delete(String id)
    {
        String sql = "DELETE FROM bank_transactions WHERE id = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, id);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot sterge tranzactia.", e);
        }
    }

    private void fillStatement(PreparedStatement statement, Tranzactie tranzactie) throws SQLException
    {
        statement.setString(1, tranzactie.getId());
        statement.setDouble(2, tranzactie.getSuma());
        statement.setTimestamp(3, Timestamp.valueOf(tranzactie.getDataOra()));
        statement.setString(4, tranzactie.getTip().name());
        statement.setString(5, tranzactie.getContSursa().getIban());
        if (tranzactie.getContDestinatie() == null)
        {
            statement.setObject(6, null);
        }
        else
        {
            statement.setString(6, tranzactie.getContDestinatie().getIban());
        }
        statement.setString(7, tranzactie.getDescriere());
    }

    private Tranzactie mapTranzactie(ResultSet result) throws SQLException
    {
        String ibanSursa = result.getString("cont_sursa_iban");
        String ibanDestinatie = result.getString("cont_destinatie_iban");
        Cont contSursa = contRepository.read(ibanSursa)
                .orElseThrow(() -> new IllegalStateException("Cont sursa lipsa pentru IBAN: " + ibanSursa));
        Cont contDestinatie = null;
        if (ibanDestinatie != null)
        {
            contDestinatie = contRepository.read(ibanDestinatie)
                    .orElseThrow(() -> new IllegalStateException("Cont destinatie lipsa pentru IBAN: " + ibanDestinatie));
        }
        Tranzactie tranzactie = new Tranzactie(
                result.getDouble("suma"),
                result.getTimestamp("data_ora").toLocalDateTime(),
                TipTranzactie.valueOf(result.getString("tip")),
                contSursa,
                contDestinatie,
                result.getString("descriere")
        );
        tranzactie.setId(result.getString("id"));
        return tranzactie;
    }
}
