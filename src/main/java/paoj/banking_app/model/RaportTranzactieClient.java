package paoj.banking_app.model;

import paoj.banking_app.enums.TipTranzactie;

import java.time.LocalDateTime;

public class RaportTranzactieClient
{
    private TipTranzactie tip;
    private double suma;
    private LocalDateTime dataOra;
    private String clientSursa;
    private String ibanSursa;
    private String clientDestinatie;
    private String ibanDestinatie;

    public RaportTranzactieClient(TipTranzactie tip, double suma, LocalDateTime dataOra, String clientSursa, String ibanSursa, String clientDestinatie, String ibanDestinatie)
    {
        this.tip = tip;
        this.suma = suma;
        this.dataOra = dataOra;
        this.clientSursa = clientSursa;
        this.ibanSursa = ibanSursa;
        this.clientDestinatie = clientDestinatie;
        this.ibanDestinatie = ibanDestinatie;
    }

    public TipTranzactie getTip()
    {
        return tip;
    }

    public void setTip(TipTranzactie tip)
    {
        this.tip = tip;
    }

    public double getSuma()
    {
        return suma;
    }

    public void setSuma(double suma)
    {
        this.suma = suma;
    }

    public LocalDateTime getDataOra()
    {
        return dataOra;
    }

    public void setDataOra(LocalDateTime dataOra)
    {
        this.dataOra = dataOra;
    }

    public String getClientSursa()
    {
        return clientSursa;
    }

    public void setClientSursa(String clientSursa)
    {
        this.clientSursa = clientSursa;
    }

    public String getIbanSursa()
    {
        return ibanSursa;
    }

    public void setIbanSursa(String ibanSursa)
    {
        this.ibanSursa = ibanSursa;
    }

    public String getClientDestinatie()
    {
        return clientDestinatie;
    }

    public void setClientDestinatie(String clientDestinatie)
    {
        this.clientDestinatie = clientDestinatie;
    }

    public String getIbanDestinatie()
    {
        return ibanDestinatie;
    }

    public void setIbanDestinatie(String ibanDestinatie)
    {
        this.ibanDestinatie = ibanDestinatie;
    }

    @Override
    public String toString()
    {
        String destinatie = clientDestinatie == null ? "-" : clientDestinatie + " [" + ibanDestinatie + "]";
        return "RaportTranzactieClient{tip=" + tip + ", suma=" + suma + ", dataOra=" + dataOra
                + ", sursa='" + clientSursa + " [" + ibanSursa + "]', destinatie='" + destinatie + "'}";
    }
}
