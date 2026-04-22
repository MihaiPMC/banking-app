package paoj.banking_app.model;

import paoj.banking_app.enums.TipServiciu;

public class ServiciuBancar
{
    private String nume;
    private TipServiciu tip;
    private double cost;
    private boolean activ;

    public ServiciuBancar(String nume, TipServiciu tip, double cost, boolean activ)
    {
        this.nume = nume;
        this.tip = tip;
        this.cost = cost;
        this.activ = activ;
    }

    public String getNume()
    {
        return nume;
    }

    public void setNume(String nume)
    {
        this.nume = nume;
    }

    public TipServiciu getTip()
    {
        return tip;
    }

    public void setTip(TipServiciu tip)
    {
        this.tip = tip;
    }

    public double getCost()
    {
        return cost;
    }

    public void setCost(double cost)
    {
        this.cost = cost;
    }

    public boolean isActiv()
    {
        return activ;
    }

    public void setActiv(boolean activ)
    {
        this.activ = activ;
    }

    @Override
    public String toString()
    {
        return "ServiciuBancar{nume='" + nume + "', tip=" + tip + ", cost=" + cost + " RON, activ=" + activ + "}";
    }
}
