package paoj.banking_app.model;

public class RaportClientBancar
{
    private String client;
    private long numarConturi;
    private long numarCarduri;
    private double soldTotal;

    public RaportClientBancar(String client, long numarConturi, long numarCarduri, double soldTotal)
    {
        this.client = client;
        this.numarConturi = numarConturi;
        this.numarCarduri = numarCarduri;
        this.soldTotal = soldTotal;
    }

    public String getClient()
    {
        return client;
    }

    public void setClient(String client)
    {
        this.client = client;
    }

    public long getNumarConturi()
    {
        return numarConturi;
    }

    public void setNumarConturi(long numarConturi)
    {
        this.numarConturi = numarConturi;
    }

    public long getNumarCarduri()
    {
        return numarCarduri;
    }

    public void setNumarCarduri(long numarCarduri)
    {
        this.numarCarduri = numarCarduri;
    }

    public double getSoldTotal()
    {
        return soldTotal;
    }

    public void setSoldTotal(double soldTotal)
    {
        this.soldTotal = soldTotal;
    }

    @Override
    public String toString()
    {
        return "RaportClientBancar{client='" + client + "', numarConturi=" + numarConturi
                + ", numarCarduri=" + numarCarduri + ", soldTotal=" + soldTotal + "}";
    }
}
