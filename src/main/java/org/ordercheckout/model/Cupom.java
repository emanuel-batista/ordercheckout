package org.ordercheckout.model;

import java.time.LocalDate;

public class Cupom {
    private int id;
    private double valorPorcento;
    private Double tetoDesconto;
    private LocalDate dataExpiracao;

    public Cupom(int id, double valorPorcento, Double tetoDesconto, LocalDate dataExpiracao) {
        this.id = id;
        this.valorPorcento = valorPorcento;
        this.tetoDesconto = tetoDesconto;
        this.dataExpiracao = dataExpiracao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getValorPorcento() {
        return valorPorcento;
    }

    public void setValorPorcento(double valorPorcento) {
        this.valorPorcento = valorPorcento;
    }

    public LocalDate getDataExpiracao() {
        return dataExpiracao;
    }

    public void setDataExpiracao(LocalDate dataExpiracao) {
        this.dataExpiracao = dataExpiracao;
    }

    public Double getTetoDesconto() {
        return tetoDesconto;
    }

    public void setTetoDesconto(Double tetoDesconto) {
        this.tetoDesconto = tetoDesconto;
    }
}
