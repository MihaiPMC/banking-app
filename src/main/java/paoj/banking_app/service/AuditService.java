package paoj.banking_app.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class AuditService
{
    private static final String FILE_NAME = "audit.csv";
    private static AuditService instance;

    private AuditService()
    {
    }

    public static AuditService getInstance()
    {
        if (instance == null)
        {
            instance = new AuditService();
        }
        return instance;
    }

    public void log(String actiune)
    {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, true)))
        {
            writer.println(actiune + "," + LocalDateTime.now());
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nu pot scrie in audit.csv.", e);
        }
    }
}
