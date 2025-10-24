package com.rimac.deducible.model;

public class Deducible {

    private int deducible;
    private int copago;
    private String moneda;
    private String tipo;
    private String marca;
    private String taller;

    public int getDeducible() {
        return deducible;
    }

    public void setDeducible(int deducible) {
        this.deducible = deducible;
    }

    public int getCopago() {
        return copago;
    }

    public void setCopago(int copago) {
        this.copago = copago;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getTaller() {
        return taller;
    }

    public void setTaller(String taller) {
        this.taller = taller;
    }
}
