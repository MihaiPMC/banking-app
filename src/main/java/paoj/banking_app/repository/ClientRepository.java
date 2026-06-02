package paoj.banking_app.repository;

import paoj.banking_app.database.DatabaseConnection;
import paoj.banking_app.model.Client;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements CrudRepository<Client, String>
{
    private static ClientRepository instance;

    private ClientRepository()
    {
    }

    public static ClientRepository getInstance()
    {
        if (instance == null)
        {
            instance = new ClientRepository();
        }
        return instance;
    }

    @Override
    public void create(Client client)
    {
        String sql = """
                INSERT INTO clients (cnp, nume, prenume, email, telefon, data_nasterii)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (cnp) DO UPDATE SET
                    nume = EXCLUDED.nume,
                    prenume = EXCLUDED.prenume,
                    email = EXCLUDED.email,
                    telefon = EXCLUDED.telefon,
                    data_nasterii = EXCLUDED.data_nasterii
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            fillStatement(statement, client);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot salva clientul.", e);
        }
    }

    @Override
    public Optional<Client> read(String cnp)
    {
        String sql = "SELECT * FROM clients WHERE cnp = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, cnp);
            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return Optional.of(mapClient(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi clientul.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Client> readAll()
    {
        String sql = "SELECT * FROM clients ORDER BY nume, prenume";
        List<Client> clients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                clients.add(mapClient(result));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi clientii.", e);
        }
        return clients;
    }

    @Override
    public void update(Client client)
    {
        String sql = """
                UPDATE clients
                SET nume = ?, prenume = ?, email = ?, telefon = ?, data_nasterii = ?
                WHERE cnp = ?
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, client.getNume());
            statement.setString(2, client.getPrenume());
            statement.setString(3, client.getEmail());
            statement.setString(4, client.getTelefon());
            statement.setDate(5, Date.valueOf(client.getDataNasterii()));
            statement.setString(6, client.getCnp());
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot actualiza clientul.", e);
        }
    }

    @Override
    public void delete(String cnp)
    {
        String sql = "DELETE FROM clients WHERE cnp = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, cnp);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot sterge clientul.", e);
        }
    }

    private void fillStatement(PreparedStatement statement, Client client) throws SQLException
    {
        statement.setString(1, client.getCnp());
        statement.setString(2, client.getNume());
        statement.setString(3, client.getPrenume());
        statement.setString(4, client.getEmail());
        statement.setString(5, client.getTelefon());
        statement.setDate(6, Date.valueOf(client.getDataNasterii()));
    }

    private Client mapClient(ResultSet result) throws SQLException
    {
        return new Client(
                result.getString("cnp"),
                result.getString("nume"),
                result.getString("prenume"),
                result.getString("email"),
                result.getString("telefon"),
                result.getDate("data_nasterii").toLocalDate()
        );
    }
}
