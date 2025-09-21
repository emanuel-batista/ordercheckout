package org.ordercheckout.model;

public class ResultadoCheckout {
    private double subtotal;
    private double valorDesconto;
    private double valorImposto;
    private double valorFrete;
    private double valorCashback;
    private double valorTotal;

    public ResultadoCheckout() {}

    public ResultadoCheckout(double subtotal, double valorDesconto, double valorImposto, double valorFrete, double valorCashback, double valorTotal) {
        this.subtotal = subtotal;
        this.valorDesconto = valorDesconto;
        this.valorImposto = valorImposto;
        this.valorFrete = valorFrete;
        this.valorCashback = valorCashback;
        this.valorTotal = valorTotal;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getValorDesconto() {
        return valorDesconto;
    }

    public void setValorDesconto(double valorDesconto) {
        this.valorDesconto = valorDesconto;
    }

    public double getValorImposto() {
        return valorImposto;
    }

    public void setValorImposto(double valorImposto) {
        this.valorImposto = valorImposto;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    public void setValorFrete(double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public double getValorCashback() {
        return valorCashback;
    }

    public void setValorCashback(double valorCashback) {
        this.valorCashback = valorCashback;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }
}
