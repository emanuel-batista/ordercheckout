package org.ordercheckout.model;

import org.ordercheckout.enums.RegiaoDeEntrega;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private int codigo;
    private List<ItemPedido> itens;
    private RegiaoDeEntrega regiaoDeEntrega;
    private Cupom cupom;

    public Pedido() {
        this.itens = new ArrayList<ItemPedido>();
    }

    public Pedido(int codigo, List<ItemPedido> itens, RegiaoDeEntrega regiaoDeEntrega, Cupom cupom) {
        this.codigo = codigo;
        this.itens = itens;
        this.regiaoDeEntrega = regiaoDeEntrega;
        this.cupom = cupom;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public RegiaoDeEntrega getRegiaoDeEntrega() {
        return regiaoDeEntrega;
    }

    public void setRegiaoDeEntrega(RegiaoDeEntrega regiaoDeEntrega) {
        this.regiaoDeEntrega = regiaoDeEntrega;
    }

    public Cupom getCupom() {
        return cupom;
    }

    public void setCupom(Cupom cupom) {
        this.cupom = cupom;
    }
}
