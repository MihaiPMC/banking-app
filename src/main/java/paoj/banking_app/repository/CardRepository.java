package paoj.banking_app.repository;

import paoj.banking_app.database.DatabaseConnection;
import paoj.banking_app.enums.StatusCard;
import paoj.banking_app.model.Card;
import paoj.banking_app.model.CardCredit;
import paoj.banking_app.model.CardDebit;
import paoj.banking_app.model.Cont;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CardRepository implements CrudRepository<Card, String>
{
    private static CardRepository instance;
    private final ContRepository contRepository;

    private CardRepository()
    {
        this.contRepository = ContRepository.getInstance();
    }

    public static CardRepository getInstance()
    {
        if (instance == null)
        {
            instance = new CardRepository();
        }
        return instance;
    }

    @Override
    public void create(Card card)
    {
        String sql = """
                INSERT INTO cards (numar_card, tip, cvv, data_expirare, status, iban, limita_card)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (numar_card) DO UPDATE SET
                    tip = EXCLUDED.tip,
                    cvv = EXCLUDED.cvv,
                    data_expirare = EXCLUDED.data_expirare,
                    status = EXCLUDED.status,
                    iban = EXCLUDED.iban,
                    limita_card = EXCLUDED.limita_card
                """;
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            fillStatement(statement, card);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot salva cardul.", e);
        }
    }

    @Override
    public Optional<Card> read(String numarCard)
    {
        String sql = "SELECT * FROM cards WHERE numar_card = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, numarCard);
            try (ResultSet result = statement.executeQuery())
            {
                if (result.next())
                {
                    return Optional.of(mapCard(result));
                }
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi cardul.", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Card> readAll()
    {
        String sql = "SELECT * FROM cards ORDER BY data_expirare, numar_card";
        List<Card> carduri = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                carduri.add(mapCard(result));
            }
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot citi cardurile.", e);
        }
        return carduri;
    }

    @Override
    public void update(Card card)
    {
        create(card);
    }

    @Override
    public void delete(String numarCard)
    {
        String sql = "DELETE FROM cards WHERE numar_card = ?";
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, numarCard);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new IllegalStateException("Nu pot sterge cardul.", e);
        }
    }

    private void fillStatement(PreparedStatement statement, Card card) throws SQLException
    {
        statement.setString(1, card.getNumarCard());
        statement.setString(2, getTip(card));
        statement.setString(3, card.getCvv());
        statement.setDate(4, Date.valueOf(card.getDataExpirare()));
        statement.setString(5, card.getStatus().name());
        statement.setString(6, card.getContAsociat().getIban());
        if (card instanceof CardCredit cardCredit)
        {
            statement.setDouble(7, cardCredit.getLimitaCard());
        }
        else
        {
            statement.setObject(7, null);
        }
    }

    private String getTip(Card card)
    {
        if (card instanceof CardDebit)
        {
            return "DEBIT";
        }
        if (card instanceof CardCredit)
        {
            return "CREDIT";
        }
        throw new IllegalArgumentException("Tip de card necunoscut.");
    }

    private Card mapCard(ResultSet result) throws SQLException
    {
        String iban = result.getString("iban");
        Cont cont = contRepository.read(iban)
                .orElseThrow(() -> new IllegalStateException("Cont lipsa pentru IBAN: " + iban));
        String tip = result.getString("tip");
        if ("DEBIT".equals(tip))
        {
            return new CardDebit(result.getString("numar_card"), result.getString("cvv"), result.getDate("data_expirare").toLocalDate(), StatusCard.valueOf(result.getString("status")), cont);
        }
        if ("CREDIT".equals(tip))
        {
            return new CardCredit(result.getString("numar_card"), result.getString("cvv"), result.getDate("data_expirare").toLocalDate(), StatusCard.valueOf(result.getString("status")), cont, result.getDouble("limita_card"));
        }
        throw new IllegalStateException("Tip de card necunoscut: " + tip);
    }
}
